package com.sphaweb;

import java.io.*;
import java.security.Principal;
import java.util.*;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
class Images {
  static final String PREFIX = "/api/public/images/";
  private final Sites sites;
  private final JdbcTemplate db;

  Images(Sites sites, JdbcTemplate db) {
    this.sites = sites;
    this.db = db;
  }

  record Photo(String type, byte[] body) {}

  static Photo normalize(InputStream input) throws IOException {
    try (var stream = new MemoryCacheImageInputStream(input)) {
      var readers = ImageIO.getImageReaders(stream);
      if (!readers.hasNext()) throw new IOException();
      var reader = readers.next();
      try {
        String format = reader.getFormatName().toLowerCase(Locale.ROOT);
        if (!Set.of("jpeg", "png").contains(format)) throw new IOException();
        reader.setInput(stream, true, true);
        if ((long) reader.getWidth(0) * reader.getHeight(0) > 6000000L) throw new IOException();
        var bytes = new ByteArrayOutputStream();
        if (!ImageIO.write(reader.read(0), format, bytes) || bytes.size() > 4000000)
          throw new IOException();
        return new Photo("image/" + format, bytes.toByteArray());
      } finally {
        reader.dispose();
      }
    }
  }

  @PostMapping("/manage/{slug}/images")
  @Transactional
  Map<String, String> upload(
      @PathVariable String slug, Principal user, @RequestParam MultipartFile file) {
    var site = SiteAccess.owned(sites, slug, user);
    if (site.status == Site.Status.PENDING || site.status == Site.Status.SUSPENDED)
      throw SiteAccess.missing();
    Photo photo;
    try (var in = file.getInputStream()) {
      photo = normalize(in);
    } catch (IOException | IllegalArgumentException ex) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
    }
    db.queryForObject("select id from site where id=? for update", UUID.class, site.id);
    // Keep recent unsaved uploads available to other editor tabs for one day.
    var retained = references(site.content);
    var expired =
        db.queryForList(
            "select id from site_image where site_id=? and created < now() - interval '1 day'",
            UUID.class,
            site.id);
    for (var id : expired)
      if (!retained.contains(PREFIX + id))
        db.update("delete from site_image where site_id=? and id=?", site.id, id);
    long used =
        db.queryForObject(
            "select coalesce(sum(octet_length(body)),0) from site_image where site_id=?",
            Long.class,
            site.id);
    if (used + photo.body.length > 100_000_000L)
      throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE);
    var id = UUID.randomUUID();
    db.update(
        "insert into site_image(id,site_id,content_type,body) values(?,?,?,?)",
        id,
        site.id,
        photo.type,
        photo.body);
    return Map.of("url", PREFIX + id);
  }

  static Set<String> references(Catalog.Content content) {
    Set<String> refs = new HashSet<>();
    refs.add(content.cover());
    content.sections().forEach(section -> refs.add(section.image()));
    if (content.logo() != null) refs.add(content.logo());
    content.products().forEach(p -> refs.add(p.image()));
    refs.removeIf(url -> !url.startsWith(PREFIX));
    return refs;
  }

  static void checkReferences(JdbcTemplate db, Site site, Catalog.Content content) {
    var refs = references(content);
    if (refs.isEmpty()) return;
    var owned = db.queryForList("select id from site_image where site_id=?", UUID.class, site.id);
    owned.forEach(id -> refs.remove(PREFIX + id));
    if (!refs.isEmpty()) throw SiteAccess.missing();
  }

  @GetMapping("/public/images/{id}")
  ResponseEntity<byte[]> read(
      @PathVariable UUID id, @RequestParam(required = false) UUID review, Principal user) {
    var owner = db.queryForList("select site_id from site_image where id=?", UUID.class, id);
    if (owner.isEmpty()) throw SiteAccess.missing();
    var site = sites.findById(owner.getFirst()).orElseThrow(SiteAccess::missing);
    boolean editor =
        user != null && (site.slug.equals(user.getName()) || "staff".equals(user.getName()));
    boolean preview =
        site.id.equals(review)
            && (site.status == Site.Status.DRAFT || site.status == Site.Status.APPROVED);
    if (!editor
        && (!(preview || site.status == Site.Status.LIVE)
            || !references(site.content).contains(PREFIX + id))) throw SiteAccess.missing();
    var photo =
        db.queryForObject(
            "select content_type,body from site_image where id=?",
            (r, n) -> new Photo(r.getString(1), r.getBytes(2)),
            id);
    return ResponseEntity.ok()
        .cacheControl(CacheControl.noStore())
        .contentType(MediaType.parseMediaType(photo.type))
        .body(photo.body);
  }
}
