package com.sphaweb.order;

import static org.junit.jupiter.api.Assertions.*;

import com.sphaweb.catalog.Catalog;
import java.io.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class InventoryTest {
  @Test
  void hiddenItemsCannotBeAcceptedButCanBeRestockedWithoutChangingVisibility() {
    var c = Catalog.SHOP.offer().sample();
    var p = c.products().getFirst();
    var hidden = new Catalog.Product(
        p.id(), p.name(), p.category(), p.price(), p.image(), true, 2, true, true);
    var store = new Catalog.Content(
        c.name(), "", "", "", "", c.color(), c.cover(), null, List.of(hidden), List.of());
    assertTrue(store.visible().products().isEmpty());
    var cart = List.of(new ShopOrder.Line(p.name(), p.price(), 1, p.id()));
    assertThrows(ResponseStatusException.class, () -> Inventory.adjust(store, cart, -1));
    var restored = Inventory.adjust(store, cart, 1).getFirst();
    assertEquals(3, restored.stock());
    assertTrue(restored.featured());
    assertTrue(restored.hidden());
  }

  @Test
  void acceptanceReservesStockAndCannotOversell() {
    var c = Catalog.SHOP.offer().sample();
    var p = c.products().getFirst();
    var item = new Catalog.Product(p.id(), p.name(), p.category(), p.price(), p.image(), true, 2);
    var store =
        new Catalog.Content(
            c.name(), "", "", "", "", c.color(), c.cover(), null, List.of(item), List.of());
    var cart = List.of(new ShopOrder.Line(p.name(), p.price(), 2, p.id()));
    var sold =
        new Catalog.Content(
            c.name(),
            "",
            "",
            "",
            "",
            c.color(),
            c.cover(),
            null,
            Inventory.adjust(store, cart, -1),
            List.of());
    assertEquals(0, sold.products().getFirst().stock());
    assertThrows(ResponseStatusException.class, () -> Inventory.adjust(sold, cart, -1));
    assertEquals(store.products(), Inventory.adjust(sold, cart, 1));
  }
}
