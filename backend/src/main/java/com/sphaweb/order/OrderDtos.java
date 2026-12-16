package com.sphaweb.order;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

final class OrderDtos {
  private OrderDtos() {}

  record Cart(
      @NotBlank @Size(max = 120) String contact,
      @NotEmpty @Size(max = 100) Map<UUID, @NotNull @Min(1) @Max(99) Integer> items,
      @NotNull Long version) {}

  record View(
      UUID id,
      String contact,
      List<ShopOrder.Line> lines,
      ShopOrder.Status status,
      boolean notified,
      Instant created) {}
}
