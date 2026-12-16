package com.sphaweb.website;

import com.sphaweb.catalog.Catalog;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;

final class SiteDtos {
  private SiteDtos() {}

  record PublicView(String slug, Catalog design, Catalog.Content content, Long version) {}

  record Management(
      UUID id,
      PublicView site,
      String contact,
      Site.Status status,
      int setup,
      int monthly,
      LocalDate renewal,
      String paymentRef,
      String chat,
      String domain,
      Long version) {}

  record Purchase(
      @Pattern(regexp = "[a-z][a-z0-9-]{2,47}") @NotNull String slug,
      @NotNull Catalog design,
      @NotBlank @Size(max = 90) String name,
      @NotBlank @Size(max = 120) String contact,
      @Size(max = 64) String password,
      Integer setup,
      Integer monthly) {}

  record Receipt(UUID id, String khqr) {}

  record Change(
      @NotNull Long version,
      @NotNull Site.Status status,
      @Size(max = 120) String reference,
      @Pattern(regexp = "-?[0-9]{1,20}|") String chat) {}

  record Edit(@NotNull Long version, @Valid @NotNull Catalog.Content content) {}

  record Settings(
      @NotNull Long version,
      @NotBlank @Size(max = 120) String contact,
      @Size(max = 253) @Pattern(regexp = "(?i)([a-z0-9][a-z0-9-]{0,62}\\.)+[a-z]{2,63}")
          String domain,
      LocalDate renewal) {}
}
