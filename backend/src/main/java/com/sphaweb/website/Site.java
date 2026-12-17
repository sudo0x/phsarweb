package com.sphaweb.website;

import com.sphaweb.catalog.Catalog;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
public class Site {
  public enum Status {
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

  public UUID id() {
    return id;
  }

  public Long version() {
    return version;
  }

  public String slug() {
    return slug;
  }

  public String chat() {
    return chat;
  }

  public Catalog.Content content() {
    return content;
  }

  public boolean acceptsOrders() {
    return status == Status.LIVE && design.acceptsOrders();
  }

  public void replaceProducts(List<Catalog.Product> products) {
    content =
        new Catalog.Content(
            content.name(),
            content.description(),
            content.location(),
            content.hours(),
            content.telegram(),
            content.color(),
            content.cover(),
            content.logo(),
            products,
            content.sections(),
            content.layout(),
            content.theme());
  }
}
