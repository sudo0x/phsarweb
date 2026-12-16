package com.sphaweb.order;

import static com.sphaweb.order.ShopOrder.Status.*;
import static org.springframework.http.HttpStatus.CONFLICT;

import com.sphaweb.common.Results;
import com.sphaweb.notification.Notifications;
import com.sphaweb.order.OrderDtos.Cart;
import com.sphaweb.order.OrderDtos.View;
import com.sphaweb.website.Site;
import com.sphaweb.website.SiteAccess;
import com.sphaweb.website.Sites;
import java.security.Principal;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class OrderService {
  private final Sites sites;
  private final Orders orders;
  private final Notifications notifications;

  OrderService(Sites sites, Orders orders, Notifications notifications) {
    this.sites = sites;
    this.orders = orders;
    this.notifications = notifications;
  }

  @Transactional
  UUID create(String slug, Cart cart) {
    Site s = sites.lockBySlug(slug).filter(Site::acceptsOrders).orElseThrow(SiteAccess::missing);
    SiteAccess.check(s, cart.version());
    var order = new ShopOrder();
    order.siteId = s.id();
    order.contact = cart.contact();
    order.lines =
        s.content().products().stream()
            .filter(
                p ->
                    p.available()
                        && cart.items().containsKey(p.id())
                        && (p.stock() == null || p.stock() >= cart.items().get(p.id())))
            .map(p -> OrderMapper.line(p, cart.items().get(p.id())))
            .toList();
    if (order.lines.size() != cart.items().size())
      throw new ResponseStatusException(CONFLICT, "CART_CHANGED");
    orders.saveAndFlush(order);
    notifications.order(s.id(), order.id, s.chat());
    return order.id;
  }

  List<View> list(String slug, Principal user) {
    var s = SiteAccess.owned(sites, slug, user);
    return orders.findBySiteIdOrderByCreatedDesc(s.id()).stream().map(OrderMapper::view).toList();
  }

  @Transactional
  void update(String slug, UUID id, String action, Principal user) {
    var s = SiteAccess.owned(sites, slug, user);
    var o = orders.findBySiteIdAndId(s.id(), id).orElseThrow(SiteAccess::missing);
    if (action.equals("RETRY") && !o.notified) {
      notifications.order(s.id(), o.id, s.chat());
      return;
    }
    if (action.equals("ACCEPTED") && o.status == NEW) {
      s.replaceProducts(Inventory.adjust(s.content(), o.lines, -1));
      o.status = ACCEPTED;
    } else if (action.equals("COMPLETED") && o.status == ACCEPTED) o.status = COMPLETED;
    else if (action.equals("CANCELLED") && (o.status == NEW || o.status == ACCEPTED)) {
      if (o.status == ACCEPTED) s.replaceProducts(Inventory.adjust(s.content(), o.lines, 1));
      o.status = CANCELLED;
    } else throw new ResponseStatusException(CONFLICT, "INVALID_ORDER_STATE");
  }

  Results<View> page(String slug, Principal user, ShopOrder.Status status, int page, int size) {
    Results.validate(page, size);
    var site = SiteAccess.owned(sites, slug, user);
    var request = PageRequest.of(page, size, Sort.by("created", "id").descending());
    var slice =
        status == null
            ? orders.findBySiteId(site.id(), request)
            : orders.findBySiteIdAndStatus(site.id(), status, request);
    return new Results<>(slice.map(OrderMapper::view).getContent(), page, size, slice.hasNext());
  }
}
