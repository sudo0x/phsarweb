package com.sphaweb.website;

import com.sphaweb.catalog.Catalog;
import com.sphaweb.website.ImageCodec.Photo;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

@Repository
class ImageRepository {
  private final JdbcTemplate db;

  ImageRepository(JdbcTemplate db) {
    this.db = db;
  }

  static final String PREFIX = "/api/public/images/";

  void store(Site site, UUID id, Photo photo) {
    // Keep recent unsaved uploads available to other editor tabs for one day.
    var retained = references(site.content);
    var expired =
        db.queryForList(
            "select id from site_image where site_id=? and created < now() - interval '1 day'",
            UUID.class,
            site.id);
    for (var expiredId : expired)
      if (!retained.contains(PREFIX + expiredId))
        db.update("delete from site_image where site_id=? and id=?", site.id, expiredId);
    long used =
        db.queryForObject(
            "select coalesce(sum(octet_length(body)),0) from site_image where site_id=?",
            Long.class,
            site.id);
    if (used + photo.body().length > 100_000_000L)
      throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE);

    db.update(
        "insert into site_image(id,site_id,content_type,body) values(?,?,?,?)",
        id,
        site.id,
        photo.type(),
        photo.body());
  }

  static Set<String> references(Catalog.Content content) {
    Set<String> refs = new HashSet<>();
    refs.add(content.cover());
    if (content.layout() != null) content.layout().forEach(block -> refs.addAll(block.photos()));
    content.sections().forEach(section -> refs.add(section.image()));
    if (content.logo() != null) refs.add(content.logo());
    content.products().forEach(p -> refs.add(p.image()));
    refs.removeIf(url -> !url.startsWith(PREFIX));
    return refs;
  }

  void checkReferences(Site site, Catalog.Content content) {
    var refs = references(content);
    if (refs.isEmpty()) return;
    var owned = db.queryForList("select id from site_image where site_id=?", UUID.class, site.id);
    owned.forEach(id -> refs.remove(PREFIX + id));
    if (!refs.isEmpty()) throw SiteAccess.missing();
  }

  UUID owner(UUID id) {
    var owner = db.queryForList("select site_id from site_image where id=?", UUID.class, id);
    if (owner.isEmpty()) throw SiteAccess.missing();

    return owner.getFirst();
  }

  Photo load(UUID id) {
    return db
        .query(
            "select content_type,body from site_image where id=?",
            (r, n) -> new Photo(r.getString(1), r.getBytes(2)),
            id)
        .stream()
        .findFirst()
        .orElseThrow(SiteAccess::missing);
  }
}
