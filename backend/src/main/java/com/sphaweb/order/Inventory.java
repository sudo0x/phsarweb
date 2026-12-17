package com.sphaweb.order;

import com.sphaweb.catalog.Catalog;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

final class Inventory {
  // Requests do not reserve inventory until the merchant accepts them.
  static List<Catalog.Product> adjust(
      Catalog.Content c, List<ShopOrder.Line> lines, int direction) {
    Map<UUID, Integer> quantities = new HashMap<>();
    for (var line : lines)
      if (line.productId() != null) quantities.put(line.productId(), line.quantity());
    var products =
        c.products().stream()
            .map(
                p -> {
                  Integer count = quantities.remove(p.id());
                  if (count == null) return p;
                  if (direction < 0 && !p.orderable()) throw conflict();
                  if (p.stock() == null) return p;
                  int stock = p.stock() + direction * count;
                  if (stock < 0 || stock > 1000000) throw conflict();
                  return new Catalog.Product(
                      p.id(), p.name(), p.category(), p.price(), p.image(), p.available(), stock,
                      p.hidden(), p.featured());
                })
            .toList();
    if (direction < 0 && !quantities.isEmpty()) throw conflict();

    return products;
  }

  private static ResponseStatusException conflict() {
    return new ResponseStatusException(HttpStatus.CONFLICT);
  }
}
