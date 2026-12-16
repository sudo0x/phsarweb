package com.sphaweb.order;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
class ShopOrder {
  enum Status {
    NEW,
    ACCEPTED,
    COMPLETED,
    CANCELLED
  }

  record Line(String name, BigDecimal price, int quantity, UUID productId) {}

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
}
