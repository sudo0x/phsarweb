package com.sphaweb.order;

import com.sphaweb.common.Results;
import com.sphaweb.order.OrderDtos.Cart;
import com.sphaweb.order.OrderDtos.View;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class OrderController {
  private final OrderService service;

  OrderController(OrderService service) {
    this.service = service;
  }

  @PostMapping("/public/sites/{slug}/orders")
  UUID create(@PathVariable String slug, @Valid @RequestBody Cart cart) {
    return service.create(slug, cart);
  }

  @GetMapping("/manage/{slug}/orders")
  List<View> list(@PathVariable String slug, Principal user) {
    return service.list(slug, user);
  }

  @PostMapping("/manage/{slug}/orders/{id}")
  void update(
      @PathVariable String slug,
      @PathVariable UUID id,
      @RequestParam String action,
      Principal user) {
    service.update(slug, id, action, user);
  }

  @GetMapping("/manage/{slug}/orders/page")
  Results<View> page(
      @PathVariable String slug,
      Principal user,
      @RequestParam(required = false) ShopOrder.Status status,
      @RequestParam(defaultValue = "") String query,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "25") int size) {
    return service.page(slug, user, status, query, page, size);
  }
}
