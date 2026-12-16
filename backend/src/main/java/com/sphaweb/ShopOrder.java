package com.sphaweb;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.jpa.repository.JpaRepository;

@Entity
class ShopOrder {
  enum Status {
    NEW,
    ACCEPTED,
    COMPLETED,
    CANCELLED
  }

  record Line(String name, BigDecimal price, int quantity, UUID productId) {}

  record View(
      UUID id,
      String contact,
      List<Line> lines,
      Status status,
      boolean notified,
      Instant created) {}

  @Id UUID id = UUID.randomUUID();
  @Version Long version;
  UUID siteId;
  String contact;

  @JdbcTypeCode(SqlTypes.JSON)
  List<Line> lines;

  @Enumerated(EnumType.STRING)
  Status status = Status.NEW;

  boolean notified;
  Instant created = Instant.now();

  View view() {
    return new View(id, contact, lines, status, notified, created);
  }
}

interface Orders extends JpaRepository<ShopOrder, UUID> {
  List<ShopOrder> findBySiteIdOrderByCreatedDesc(UUID siteId);

  Optional<ShopOrder> findBySiteIdAndId(UUID siteId, UUID id);
}
