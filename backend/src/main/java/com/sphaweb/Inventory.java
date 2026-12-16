package com.sphaweb;

import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

final class Inventory {
  // Requests do not reserve inventory until the merchant accepts them.
  static Catalog.Content adjust(Catalog.Content c, List<ShopOrder.Line> lines, int direction) {
    Map<UUID, Integer> quantities = new HashMap<>();
    for (var line : lines)
      if (line.productId() != null) quantities.put(line.productId(), line.quantity());
    var products =
        c.products().stream()
            .map(
                p -> {
                  Integer count = quantities.remove(p.id());
                  if (count == null) return p;
                  if (direction < 0 && !p.available()) throw conflict();
                  if (p.stock() == null) return p;
                  int stock = p.stock() + direction * count;
                  if (stock < 0 || stock > 1000000) throw conflict();
                  return new Catalog.Product(
                      p.id(), p.name(), p.category(), p.price(), p.image(), p.available(), stock);
                })
            .toList();
    if (direction < 0 && !quantities.isEmpty()) throw conflict();
    return new Catalog.Content(
        c.name(),
        c.description(),
        c.location(),
        c.hours(),
        c.telegram(),
        c.color(),
        c.cover(),
        c.logo(),
        products,
        c.sections());
  }

  private static ResponseStatusException conflict() {
    return new ResponseStatusException(HttpStatus.CONFLICT);
  }
}
