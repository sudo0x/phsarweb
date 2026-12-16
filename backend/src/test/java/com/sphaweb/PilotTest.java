package com.sphaweb;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

class PilotTest {
  @Test
  void repeatStaffLoginSurvivesCredentialErasure() {
    var encoder = new BCryptPasswordEncoder(4);
    var users = new Security().users(mock(Sites.class), encoder, "test password");
    ((User) users.loadUserByUsername("staff")).eraseCredentials();
    assertTrue(encoder.matches("test password", users.loadUserByUsername("staff").getPassword()));
  }

  @Test
  void ownerCannotManageAnotherSite() {
    var sites = mock(Sites.class);
    assertThrows(
        ResponseStatusException.class, () -> SiteAccess.owned(sites, "other", () -> "mine"));
    verifyNoInteractions(sites);
  }

  @Test
  void weddingRejectsProducts() {
    assertThrows(
        ResponseStatusException.class,
        () -> Catalog.WEDDING.validate(Catalog.CAFE.offer().sample()));
  }

  @Test
  void ordersUseStoredPricesAndSurviveFailedAlerts() {
    var sites = mock(Sites.class);
    var orders = mock(Orders.class);
    var alerts = mock(Alerts.class);
    var controller = new OrderController(sites, orders, alerts);
    var s = new Site();
    s.status = Site.Status.LIVE;
    s.design = Catalog.SHOP;
    s.content = s.design.offer().sample();
    s.version = 1L;
    var product = s.content.products().getFirst();
    when(sites.findBySlug("store")).thenReturn(Optional.of(s));
    controller.create("store", new OrderController.Cart("test", Map.of(product.id(), 2), 1L));
    verify(orders)
        .saveAndFlush(
            argThat(
                o ->
                    o.siteId.equals(s.id)
                        && !o.notified
                        && o.lines.getFirst().price().equals(product.price())));
    assertThrows(
        ResponseStatusException.class,
        () ->
            controller.create(
                "store", new OrderController.Cart("test", Map.of(product.id(), 2), 0L)));
  }
}
