package com.sphaweb.catalog;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

@Repository
public class ListingRepository {
  private final JdbcTemplate db;

  ListingRepository(JdbcTemplate db) {
    this.db = db;
  }

  public Listing active(Catalog design) {
    return db
        .query(
            "select design,setup,monthly,active from listing where design=? and active for share",
            ListingMapper::fromRow,
            design.name())
        .stream()
        .findFirst()
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "OFFER_UNAVAILABLE"));
  }

  List<Listing> all() {
    return db.query(
        "select design,setup,monthly,active from listing order by setup, design",
        ListingMapper::fromRow);
  }

  void create(Catalog design) {
    db.update(
        "insert into listing(design,setup,monthly,active) values(?,?,?,false)",
        design.name(),
        design.setup,
        design.monthly);
  }

  boolean remove(Catalog design) {
    return db.update("delete from listing where design=? and not active", design.name()) == 1;
  }

  boolean update(Listing listing) {
    return db.update(
            "update listing set setup=?,monthly=?,active=? where design=?",
            listing.setup(),
            listing.monthly(),
            listing.active(),
            listing.design().name())
        == 1;
  }
}
