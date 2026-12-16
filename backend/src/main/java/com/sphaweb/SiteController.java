package com.sphaweb;

import static com.sphaweb.Site.Status.*;
import static com.sphaweb.SiteAccess.*;
import static org.springframework.http.HttpStatus.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.security.Principal;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.*;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
class SiteController {
  private final Sites sites;
  private final BCryptPasswordEncoder encoder;
  private final JdbcTemplate jdbc;
  private final Alerts alerts;

  SiteController(Sites sites, BCryptPasswordEncoder encoder, JdbcTemplate jdbc, Alerts alerts) {
    this.sites = sites;
    this.encoder = encoder;
    this.jdbc = jdbc;
    this.alerts = alerts;
  }

  record Purchase(
      @Pattern(regexp = "[a-z][a-z0-9-]{2,47}") @NotNull String slug,
      @NotNull Catalog design,
      @NotBlank @Size(max = 90) String name,
      @NotBlank @Size(max = 120) String contact,
      @Size(max = 64) String password) {}

  record Receipt(UUID id, String khqr) {}

  record Change(
      @NotNull Long version,
      @NotNull Site.Status status,
      @Size(max = 120) String reference,
      @Pattern(regexp = "-?[0-9]{1,20}|") String chat) {}

  record Edit(@NotNull Long version, @Valid @NotNull Catalog.Content content) {}

  @GetMapping("/public/catalog")
  List<Catalog.Offer> offers() {
    return Arrays.stream(Catalog.values()).map(Catalog::offer).toList();
  }

  @PostMapping("/public/purchases")
  Receipt buy(@Valid @RequestBody Purchase request, @Value("${KHQR_URL:}") String khqr) {
    if ("staff".equals(request.slug())) throw new ResponseStatusException(CONFLICT);
    var s = new Site();
    s.slug = request.slug();
    s.contact = request.contact();
    s.design = request.design();
    if (s.design != Catalog.WEDDING) {
      if (request.password() == null
          || request.password().isBlank()
          || request.password().length() < 10
          || request.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
        throw new ResponseStatusException(BAD_REQUEST);
      s.secret = encoder.encode(request.password());
    }
    var c = s.design.offer().sample();
    s.content =
        new Catalog.Content(request.name(), "", "", "", "", c.color(), c.cover(), List.of());
    s.setup = s.design.setup;
    s.monthly = s.design.monthly;
    sites.saveAndFlush(s);
    alerts.staff(s.slug);
    return new Receipt(s.id, khqr);
  }

  @GetMapping("/public/sites/{slug}")
  Site.PublicView live(@PathVariable String slug) {
    return sites
        .findBySlug(slug)
        .filter(s -> s.status == LIVE)
        .orElseThrow(SiteAccess::missing)
        .view();
  }

  @GetMapping("/public/preview/{id}")
  Site.Management preview(@PathVariable UUID id) {
    var m = sites.findById(id).orElseThrow(SiteAccess::missing);
    return new Site.Management(
        id, m.view(), null, m.status, m.setup, m.monthly, m.renewal, null, null, m.version);
  }

  @PostMapping("/public/preview/{id}/approve")
  @Transactional
  void approve(@PathVariable UUID id, @RequestParam long version) {
    var s = sites.findById(id).orElseThrow(SiteAccess::missing);
    check(s, version);
    if (s.status != DRAFT) throw new ResponseStatusException(CONFLICT);
    transition(s, APPROVED, "buyer");
  }

  @GetMapping("/manage/sites")
  List<Site.Management> list(Principal user) {
    if ("staff".equals(user.getName()))
      return sites.findAll(Sort.by("created").descending()).stream().map(Site::manage).toList();
    return sites.findBySlug(user.getName()).stream().map(Site::manage).toList();
  }

  @PutMapping("/manage/sites/{slug}")
  @Transactional
  void edit(@PathVariable String slug, Principal user, @Valid @RequestBody Edit edit) {
    var s = owned(sites, slug, user);
    check(s, edit.version());
    if (s.status == PENDING || s.status == SUSPENDED) throw new ResponseStatusException(CONFLICT);
    s.design.validate(edit.content());
    s.content = edit.content();
    if (s.status == APPROVED) transition(s, DRAFT, user.getName());
  }

  @PostMapping("/staff/{slug}")
  @Transactional
  void update(@PathVariable String slug, @Valid @RequestBody Change change) {
    var s = sites.findBySlug(slug).orElseThrow(SiteAccess::missing);
    check(s, change.version());
    var next = change.status();
    boolean allowed =
        switch (s.status) {
          case PENDING -> next == DRAFT;
          case DRAFT -> next == DRAFT;
          case APPROVED, SUSPENDED -> next == LIVE;
          case LIVE -> next == SUSPENDED || next == LIVE;
        };
    if (!allowed) throw new ResponseStatusException(CONFLICT);
    if (s.status == PENDING) {
      if (change.reference() == null || change.reference().isBlank())
        throw new ResponseStatusException(BAD_REQUEST);
      s.paymentRef = change.reference().strip();
    }
    if (s.status == APPROVED)
      s.renewal = LocalDate.now(ZoneId.of("Asia/Phnom_Penh")).plusMonths(s.monthly == 0 ? 12 : 1);
    s.chat = change.chat();
    transition(s, next, "staff");
  }

  private void transition(Site site, Site.Status status, String actor) {
    site.status = status;
    jdbc.update(
        "insert into site_event(site_id,actor,status) values(?,?,?)",
        site.id,
        actor,
        status.name());
  }
}

@RestControllerAdvice
class Conflicts {
  @ExceptionHandler({
    DataIntegrityViolationException.class,
    OptimisticLockingFailureException.class
  })
  @ResponseStatus(CONFLICT)
  void conflict() {}
}
