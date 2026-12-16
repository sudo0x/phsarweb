package com.sphaweb;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.jpa.repository.JpaRepository;

@Entity
class Site {
  enum Status {
    PENDING,
    DRAFT,
    APPROVED,
    LIVE,
    SUSPENDED
  }

  @Id UUID id = UUID.randomUUID();
  @Version Long version;
  String slug, contact, secret, paymentRef, chat, domain;

  @Enumerated(EnumType.STRING)
  Catalog design;

  @Enumerated(EnumType.STRING)
  Status status = Status.PENDING;

  @JdbcTypeCode(SqlTypes.JSON)
  Catalog.Content content;

  int setup, monthly;
  LocalDate renewal;
  Instant created = Instant.now();

  record PublicView(String slug, Catalog design, Catalog.Content content, Long version) {}

  record Management(
      UUID id,
      PublicView site,
      String contact,
      Status status,
      int setup,
      int monthly,
      LocalDate renewal,
      String paymentRef,
      String chat,
      String domain,
      Long version) {}

  PublicView view() {
    return new PublicView(slug, design, content, version);
  }

  Management manage() {
    return new Management(
        id, view(), contact, status, setup, monthly, renewal, paymentRef, chat, domain, version);
  }
}

interface Sites extends JpaRepository<Site, UUID> {
  Optional<Site> findBySlug(String slug);
}
