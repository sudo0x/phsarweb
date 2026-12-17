package com.sphaweb.order;

import static org.junit.jupiter.api.Assertions.*;

import com.sphaweb.DatabaseTest;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

@DatabaseTest
class OrderPageTest {
  @Autowired JdbcTemplate db;
  @Autowired OrderService service;

  @Test
  void pagesOnlyIncludeOrdersForThisStoreAndStatus() {
    for (String slug : new String[] {"lotus", "banyan"}) {
      var site = UUID.randomUUID();
      db.update(
          """
insert into site(id,slug,design,contact,status,content,setup,monthly,created,version,secret)
values(?,?,'SHOP','test','LIVE','{}',59,5,now(),0,'fixture')
""",
          site,
          slug);
      for (String status : new String[] {"NEW", "NEW", "ACCEPTED"}) {
        db.update(
            """
            insert into shop_order(id,site_id,contact,lines,status,notified,created,version)
            values(?,?,?,'[]',?,false,now(),0)
            """,
            UUID.randomUUID(),
            site,
            slug,
            status);
      }
    }
    var page = service.page("lotus", () -> "lotus", ShopOrder.Status.NEW, "", 0, 1);
    assertTrue(page.hasNext());
    assertTrue(service.page("lotus", () -> "lotus", null, "banyan", 0, 1).items().isEmpty());
    assertEquals(
        1,
        service
            .page("lotus", () -> "lotus", null, page.items().getFirst().id().toString(), 0, 2)
            .items()
            .size());
    assertEquals(
        2, service.page("lotus", () -> "lotus", ShopOrder.Status.NEW, "LOT", 0, 5).items().size());
    assertEquals("lotus", page.items().getFirst().contact());
    assertEquals(ShopOrder.Status.NEW, page.items().getFirst().status());
    var last = service.page("lotus", () -> "lotus", ShopOrder.Status.NEW, "", 1, 1);
    assertFalse(last.hasNext());
    assertNotEquals(page.items().getFirst().id(), last.items().getFirst().id());
    assertEquals(3, service.page("lotus", () -> "lotus", null, "", 0, 25).items().size());
  }
}
