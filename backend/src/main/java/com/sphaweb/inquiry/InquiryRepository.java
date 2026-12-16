package com.sphaweb.inquiry;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

@Repository
class InquiryRepository {
  private final JdbcTemplate db;

  InquiryRepository(JdbcTemplate db) {
    this.db = db;
  }

  record Inquiry(UUID id, String contact, String message, boolean handled, Instant created) {}

  void insert(String contact, String message) {
    db.update(
        "insert into inquiry(id,contact,message) values(?,?,?)",
        UUID.randomUUID(),
        contact,
        message);
  }

  List<Inquiry> inbox() {
    return db.query(
        "select id,contact,message,handled,created from inquiry order by handled,created desc limit"
            + " 100",
        (r, i) ->
            new Inquiry(
                r.getObject(1, UUID.class),
                r.getString(2),
                r.getString(3),
                r.getBoolean(4),
                r.getTimestamp(5).toInstant()));
  }

  void resolve(UUID id, boolean handled) {
    if (db.update("update inquiry set handled=? where id=?", handled, id) != 1)
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "INQUIRY_NOT_FOUND");
  }
}
