package com.sphaweb;

import static com.sphaweb.ShopOrder.Status.*;
import static org.springframework.http.HttpStatus.CONFLICT;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.security.Principal;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
class OrderController {
  private final Sites sites;
  private final Orders orders;
  private final Alerts alerts;

  OrderController(Sites sites, Orders orders, Alerts alerts) {
    this.sites = sites;
    this.orders = orders;
    this.alerts = alerts;
  }

  record Cart(
      @NotBlank @Size(max = 120) String contact,
      @NotEmpty @Size(max = 100) Map<UUID, @NotNull @Min(1) @Max(99) Integer> items,
      @NotNull Long version) {}

  @PostMapping("/public/sites/{slug}/orders")
  UUID create(@PathVariable String slug, @Valid @RequestBody Cart cart) {
    Site s =
        sites
            .findBySlug(slug)
            .filter(site -> site.status == Site.Status.LIVE && site.design == Catalog.SHOP)
            .orElseThrow(SiteAccess::missing);
    SiteAccess.check(s, cart.version());
    var order = new ShopOrder();
    order.siteId = s.id;
    order.contact = cart.contact();
    order.lines =
        s.content.products().stream()
            .filter(
                p ->
                    p.available()
                        && cart.items().containsKey(p.id())
                        && (p.stock() == null || p.stock() >= cart.items().get(p.id())))
            .map(p -> new ShopOrder.Line(p.name(), p.price(), cart.items().get(p.id()), p.id()))
            .toList();
    if (order.lines.size() != cart.items().size()) throw new ResponseStatusException(CONFLICT);
    orders.saveAndFlush(order);
    notifyShop(s, order);
    return order.id;
  }

  @GetMapping("/manage/{slug}/orders")
  List<ShopOrder.View> list(@PathVariable String slug, Principal user) {
    var s = SiteAccess.owned(sites, slug, user);
    return orders.findBySiteIdOrderByCreatedDesc(s.id).stream().map(ShopOrder::view).toList();
  }

  @PostMapping("/manage/{slug}/orders/{id}")
  @org.springframework.transaction.annotation.Transactional
  void update(
      @PathVariable String slug,
      @PathVariable UUID id,
      @RequestParam String action,
      Principal user) {
    var s = SiteAccess.owned(sites, slug, user);
    var o = orders.findBySiteIdAndId(s.id, id).orElseThrow(SiteAccess::missing);
    if (action.equals("RETRY") && !o.notified) {
      notifyShop(s, o);
      return;
    }
    if (action.equals("ACCEPTED") && o.status == NEW) {
      s.content = Inventory.adjust(s.content, o.lines, -1);
      o.status = ACCEPTED;
    } else if (action.equals("COMPLETED") && o.status == ACCEPTED) o.status = COMPLETED;
    else if (action.equals("CANCELLED") && (o.status == NEW || o.status == ACCEPTED)) {
      if (o.status == ACCEPTED) s.content = Inventory.adjust(s.content, o.lines, 1);
      o.status = CANCELLED;
    } else throw new ResponseStatusException(CONFLICT);
    orders.save(o);
  }

  private void notifyShop(Site s, ShopOrder o) {
    if (alerts.send(s.chat, "Order " + o.id + " for " + s.slug + " — open your dashboard")) {
      o.notified = true;
      orders.save(o);
    }
  }
}
