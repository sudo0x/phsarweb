package com.sphaweb.notification;

import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
class NotificationQueue {
  private final JdbcTemplate db;

  NotificationQueue(JdbcTemplate db) {
    this.db = db;
  }

  record Job(UUID id, UUID siteId, UUID orderId, String slug, String chat, int attempts) {}

  void add(UUID siteId, UUID orderId) {
    db.update(
        "insert into notification_queue(id,site_id,order_id) values(?,?,?) on conflict(order_id) do"
            + " nothing",
        UUID.randomUUID(),
        siteId,
        orderId);
  }

  // A lease lets another worker recover interrupted jobs without holding a transaction during HTTP.
  Optional<Job> claim() {
    return db
        .query(
            """
update notification_queue q set available_at=now()+interval '1 minute',attempts=q.attempts+1
from site s where s.id=q.site_id and q.id=(
select id from notification_queue where available_at<=now() order by available_at,id
limit 1 for update skip locked)
returning q.id,q.site_id,q.order_id,s.slug,s.chat,q.attempts
""",
            (r, i) ->
                new Job(
                    r.getObject(1, UUID.class),
                    r.getObject(2, UUID.class),
                    r.getObject(3, UUID.class),
                    r.getString(4),
                    r.getString(5),
                    r.getInt(6)))
        .stream()
        .findFirst();
  }

  @Transactional
  void finish(Job job, boolean sent) {
    if (!sent && job.attempts() < 3) {
      db.update(
          "update notification_queue set available_at=now()+interval '30 seconds' * attempts where"
              + " id=? and attempts=?",
          job.id(),
          job.attempts());
      return;
    }
    int removed =
        db.update(
            "delete from notification_queue where id=? and attempts=?", job.id(), job.attempts());
    if (sent && removed == 1 && job.orderId() != null)
      db.update(
          "update shop_order set notified=true,version=version+1 where id=? and site_id=?",
          job.orderId(),
          job.siteId());
  }
}
