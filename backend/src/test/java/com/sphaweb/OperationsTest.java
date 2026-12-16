package com.sphaweb;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class OperationsTest {
  @Test
  void imageDecoderValidatesActualBytes() throws Exception {
    assertThrows(
        IOException.class,
        () -> Images.normalize(new ByteArrayInputStream("not a photo".getBytes())));
    var out = new ByteArrayOutputStream();
    ImageIO.write(new BufferedImage(8, 8, BufferedImage.TYPE_INT_RGB), "jpeg", out);
    var photo = Images.normalize(new ByteArrayInputStream(out.toByteArray()));
    assertEquals("image/jpeg", photo.type());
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
    var sold = Inventory.adjust(store, cart, -1);
    assertEquals(0, sold.products().getFirst().stock());
    assertThrows(ResponseStatusException.class, () -> Inventory.adjust(sold, cart, -1));
    assertEquals(store, Inventory.adjust(sold, cart, 1));
  }
}
