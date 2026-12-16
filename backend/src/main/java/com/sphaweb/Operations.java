package com.sphaweb;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.security.Principal;
import java.time.LocalDate;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
class Operations {
  private final Sites sites;
  private final JdbcTemplate db;

  Operations(Sites sites, JdbcTemplate db) {
    this.sites = sites;
    this.db = db;
  }

  record Listing(
      Catalog design,
      @Min(1) @Max(9999) int setup,
      @Min(0) @Max(999) int monthly,
      boolean active) {}

  @GetMapping("/staff/templates")
  List<Listing> listings() {
    return db.query(
        "select * from listing order by setup",
        (r, n) ->
            new Listing(
                Catalog.valueOf(r.getString("design")),
                r.getInt("setup"),
                r.getInt("monthly"),
                r.getBoolean("active")));
  }

  @GetMapping("/public/catalog")
  List<Catalog.Offer> catalog() {
    return listings().stream()
        .filter(Listing::active)
        .map(l -> new Catalog.Offer(l.design, l.setup, l.monthly, l.design.offer().sample()))
        .toList();
  }

  @PostMapping("/staff/templates/{design}")
  void create(@PathVariable Catalog design) {
    db.update(
        "insert into listing(design,setup,monthly,active) values(?,?,?,false)",
        design.name(),
        design.setup,
        design.monthly);
  }

  @DeleteMapping("/staff/templates/{design}")
  void remove(@PathVariable Catalog design) {
    // The renderer and existing sites survive removal from the catalog.
    if (db.update("delete from listing where design=? and not active", design.name()) != 1)
      throw new ResponseStatusException(HttpStatus.CONFLICT);
  }

  @PutMapping("/staff/templates")
  void price(@Valid @RequestBody Listing offer) {
    if (offer.design == null || (offer.design == Catalog.WEDDING) != (offer.monthly == 0))
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
    db.update(
        "update listing set setup=?,monthly=?,active=? where design=?",
        offer.setup,
        offer.monthly,
        offer.active,
        offer.design.name());
  }

  record Settings(
      @NotNull Long version,
      @NotBlank @Size(max = 120) String contact,
      @Size(max = 253) @Pattern(regexp = "(?i)([a-z0-9][a-z0-9-]{0,62}\\.)+[a-z]{2,63}")
          String domain,
      LocalDate renewal) {}

  @PutMapping("/staff/{slug}/settings")
  @Transactional
  void settings(@PathVariable String slug, @RequestBody @Valid Settings form) {
    var site = sites.findBySlug(slug).orElseThrow(SiteAccess::missing);
    SiteAccess.check(site, form.version);
    site.domain = form.domain == null ? null : form.domain.toLowerCase(Locale.ROOT);
    site.contact = form.contact.strip();
    if (site.renewal != null && form.renewal != null) site.renewal = form.renewal;
    db.update("insert into site_event(site_id,actor,status) values(?,'staff','SETTINGS')", site.id);
  }

  @GetMapping("/staff/activity")
  List<Map<String, Object>> activity() {
    return db.queryForList(
        "select s.slug,e.actor,e.status,e.created from site_event e join site s on s.id=e.site_id"
            + " order by e.id desc limit 100");
  }

  record Message(
      @NotBlank @Size(max = 120) String contact, @NotBlank @Size(max = 1000) String message) {}

  @PostMapping("/public/inquiries")
  void inquire(@Valid @RequestBody Message message) {
    db.update(
        "insert into inquiry(id,contact,message) values(?,?,?)",
        UUID.randomUUID(),
        message.contact,
        message.message);
  }

  @GetMapping("/staff/inquiries")
  List<Map<String, Object>> inbox() {
    return db.queryForList("select * from inquiry order by handled,created desc limit 100");
  }

  @PutMapping("/staff/inquiries/{id}")
  void resolve(@PathVariable UUID id, @RequestParam boolean handled) {
    db.update("update inquiry set handled=? where id=?", handled, id);
  }

  @GetMapping("/manage/{slug}/stats")
  Map<String, Object> stats(@PathVariable String slug, Principal user) {
    var site = SiteAccess.owned(sites, slug, user);
    return db.queryForMap(
        """
select coalesce(sum(views),0) as total,
coalesce(sum(views) filter (where day >= (now() at time zone 'Asia/Phnom_Penh')::date-6),0) as week
from site_views where site_id=?
""",
        site.id);
  }
}
