package com.sphaweb.website;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class SiteHistory {
  private final JdbcTemplate db;

  SiteHistory(JdbcTemplate db) {
    this.db = db;
  }

  record Activity(String slug, String actor, String status, Instant created) {}

  record Stats(long total, long week) {}

  void record(Site site, String actor, String event) {
    db.update("insert into site_event(site_id,actor,status) values(?,?,?)", site.id, actor, event);
  }

  List<Activity> recent() {
    return db.query(
        """
        select s.slug,e.actor,e.status,e.created from site_event e join site s on s.id=e.site_id
        order by e.id desc limit 100
        """,
        (r, i) ->
            new Activity(
                r.getString(1), r.getString(2), r.getString(3), r.getTimestamp(4).toInstant()));
  }

  void countView(UUID id) {
    db.update(
        """
insert into site_views(site_id,day,views) values (?,(now() at time zone 'Asia/Phnom_Penh')::date,1)
on conflict(site_id,day) do update set views=site_views.views+1
""",
        id);
  }

  Stats stats(UUID id) {
    return db.queryForObject(
        """
select coalesce(sum(views),0),coalesce(sum(views) filter(where day >= (now() at time zone 'Asia/Phnom_Penh')::date-6),0)
from site_views where site_id=?
""",
        (r, i) -> new Stats(r.getLong(1), r.getLong(2)),
        id);
  }
}
