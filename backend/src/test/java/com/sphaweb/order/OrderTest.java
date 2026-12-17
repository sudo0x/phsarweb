package com.sphaweb.order;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.sphaweb.catalog.Catalog;
import com.sphaweb.notification.Notifications;
import com.sphaweb.order.OrderDtos.Cart;
import com.sphaweb.website.Site;
import com.sphaweb.website.SiteAccess;
import com.sphaweb.website.Sites;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class OrderTest {
  @Test
  void ownerCannotManageAnotherSite() {
    var sites = mock(Sites.class);
    assertThrows(
        ResponseStatusException.class, () -> SiteAccess.owned(sites, "other", () -> "mine"));
    verify(sites).manages("mine", "other");
    verifyNoMoreInteractions(sites);
  }

  @Test
  void weddingRejectsProducts() {
    assertThrows(
        ResponseStatusException.class,
        () -> Catalog.WEDDING.validate(Catalog.CAFE.offer().sample()));
  }

  @Test
  void ordersUseStoredPricesAndRejectStaleVersions() {
    var sites = mock(Sites.class);
    var orders = mock(Orders.class);
    var alerts = mock(Notifications.class);
    var service = new OrderService(sites, orders, alerts);
    var s = mock(Site.class);
    when(s.acceptsOrders()).thenReturn(true);
    when(s.id()).thenReturn(UUID.randomUUID());
    when(s.content()).thenReturn(Catalog.SHOP.offer().sample());
    when(s.version()).thenReturn(1L);
    var product = s.content().products().getFirst();
    when(sites.lockBySlug("store")).thenReturn(Optional.of(s));
    service.create("store", new Cart("test", Map.of(product.id(), 2), 1L));
    verify(orders)
        .saveAndFlush(
            argThat(
                o ->
                    o.siteId.equals(s.id())
                        && !o.notified
                        && o.lines.getFirst().price().equals(product.price())));
    assertThrows(
        ResponseStatusException.class,
        () -> service.create("store", new Cart("test", Map.of(product.id(), 2), 0L)));
  }
}
