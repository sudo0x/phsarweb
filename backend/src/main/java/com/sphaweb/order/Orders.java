package com.sphaweb.order;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface Orders extends JpaRepository<ShopOrder, UUID> {
  List<ShopOrder> findBySiteIdOrderByCreatedDesc(UUID siteId);

  Optional<ShopOrder> findBySiteIdAndId(UUID siteId, UUID id);

  @Query(
      """
      select o from ShopOrder o where o.siteId = :siteId
      and (:status is null or o.status = :status)
      and (locate(lower(:query), lower(o.contact)) > 0
           or locate(lower(:query), cast(o.id as string)) > 0)
      """)
  Slice<ShopOrder> search(UUID siteId, ShopOrder.Status status, String query, Pageable pageable);
}
