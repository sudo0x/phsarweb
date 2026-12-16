package com.sphaweb.order;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

interface Orders extends JpaRepository<ShopOrder, UUID> {
  List<ShopOrder> findBySiteIdOrderByCreatedDesc(UUID siteId);

  Optional<ShopOrder> findBySiteIdAndId(UUID siteId, UUID id);

  Slice<ShopOrder> findBySiteId(UUID siteId, Pageable pageable);

  Slice<ShopOrder> findBySiteIdAndStatus(UUID siteId, ShopOrder.Status status, Pageable pageable);
}
