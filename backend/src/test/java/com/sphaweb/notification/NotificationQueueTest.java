package com.sphaweb.notification;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

@com.sphaweb.DatabaseTest
class NotificationQueueTest {
  @Autowired NotificationQueue queue;
  @Autowired JdbcTemplate db;

  @Test
  void failedDeliveryKeepsOrderAndOnlyOneRetryCanClaimIt() {
    var site = UUID.randomUUID();
    var order = UUID.randomUUID();
    db.update(
        """
        insert into site(id,slug,design,contact,status,content,setup,monthly,created,version)
        values(?,'demo','SHOP','test','LIVE','{}',59,5,now(),0)
        """,
        site);
    db.update(
        """
        insert into shop_order(id,site_id,contact,lines,status,notified,created,version)
        values(?,?,'test','[]','NEW',false,now(),0)
        """,
        order,
        site);
    queue.add(site, order);
    queue.add(site, order);
    var job = queue.claim().orElseThrow();
    assertTrue(queue.claim().isEmpty());
    queue.finish(job, false);
    assertFalse(notified(order));
    assertTrue(queue.claim().isEmpty());
    db.update("update notification_queue set available_at=now() where order_id=?", order);
    var retry = queue.claim().orElseThrow();
    assertEquals(2, retry.attempts());
    queue.finish(job, true);
    assertFalse(notified(order));
    queue.finish(retry, true);
    assertTrue(notified(order));
    assertTrue(queue.claim().isEmpty());
  }

  private boolean notified(UUID id) {
    return Boolean.TRUE.equals(
        db.queryForObject("select notified from shop_order where id=?", Boolean.class, id));
  }
}
