package com.sphaweb.order;

import com.sphaweb.catalog.Catalog;
import com.sphaweb.order.OrderDtos.View;

final class OrderMapper {
  private OrderMapper() {}

  static ShopOrder.Line line(Catalog.Product product, int quantity) {
    return new ShopOrder.Line(product.name(), product.price(), quantity, product.id());
  }

  static View view(ShopOrder o) {
    return new View(o.id, o.contact, o.lines, o.status, o.notified, o.created);
  }
}
