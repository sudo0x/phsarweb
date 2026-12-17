package com.sphaweb.website;

import static org.junit.jupiter.api.Assertions.*;

import com.sphaweb.catalog.Catalog;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

@com.sphaweb.DatabaseTest
class PostgresTest {
  @Autowired SiteController controller;
  @Autowired JdbcTemplate db;
  @Autowired jakarta.persistence.EntityManager em;

  @Test
  void staffCannotPublishBeforeApproval() {
    var slug = "demo-" + UUID.randomUUID();
    var receipt =
        controller.buy(new SiteDtos.Purchase(slug, Catalog.WEDDING, "Demo", "Demo", null, 19, 0));
    var id = receipt.id();
    var draft = new SiteDtos.Change(0L, Site.Status.DRAFT, slug, null);
    controller.update(slug, draft);
    em.flush();
    long version = controller.preview(id).version();
    assertThrows(
        ResponseStatusException.class,
        () -> controller.update(slug, new SiteDtos.Change(version, Site.Status.LIVE, null, null)));
  }

  @Test
  void editAfterApprovalRequiresAnotherReview() {
    var slug = "demo-" + UUID.randomUUID();
    var id =
        controller
            .buy(new SiteDtos.Purchase(slug, Catalog.WEDDING, "Demo", "Demo", null, 19, 0))
            .id();
    controller.update(slug, new SiteDtos.Change(0L, Site.Status.DRAFT, slug, null));
    em.flush();
    controller.approve(id, 1L);
    em.flush();
    controller.edit(slug, () -> "staff", new SiteDtos.Edit(2L, Catalog.WEDDING.offer().sample()));
    assertEquals(Site.Status.DRAFT, controller.preview(id).status());
    assertEquals(
        4, db.queryForObject("select count(*) from site_event where site_id=?", Integer.class, id));
  }

  @Autowired StaffDirectory directory;

  private com.sphaweb.common.Results<StaffDirectory.Entry> search(
      String query, Site.Status status, int page, int size) {
    return directory.search(query, status, StaffDirectory.Scope.ALL, List.of(), page, size);
  }

  @Test
  void directoryPaginatesWithStableOrderingAndCountsAcrossPages() {
    for (int i = 0; i < 3; i++) {
      controller.buy(
          new SiteDtos.Purchase("demo-" + i, Catalog.WEDDING, "Lotus " + i, "test", null, 19, 0));
    }
    var first = search("lotus", Site.Status.PENDING, 0, 2);
    var last = search("Lotus", Site.Status.PENDING, 1, 2);
    assertEquals(2, first.items().size());
    assertTrue(first.hasNext());
    assertEquals(1, last.items().size());
    assertFalse(last.hasNext());
    assertFalse(first.items().contains(last.items().getFirst()));
    assertEquals(3, directory.totals().pendingSites());
    assertTrue(search("lotus", Site.Status.LIVE, 0, 2).items().isEmpty());
    assertThrows(ResponseStatusException.class, () -> search("", null, 0, 101));
    db.update(
        "update site set status='LIVE', renewal=case when slug='demo-0' then date '2020-01-01' when"
            + " slug='demo-1' then date '2099-01-01' end where slug like 'demo-%'");
    var attention =
        directory.search(
            "amour", null, StaffDirectory.Scope.ATTENTION, List.of(Catalog.WEDDING), 0, 1);
    assertEquals("demo-0", attention.items().getFirst().slug());
    assertFalse(attention.hasNext());
    assertEquals(
        2,
        directory
            .search("", null, StaffDirectory.Scope.SUBSCRIPTIONS, List.of(), 0, 10)
            .items()
            .size());
    assertEquals(3, directory.totals().liveSites());
  }

  @Test
  void previewExcludesStaffFields() {
    var site = new Site();
    site.content = com.sphaweb.catalog.Catalog.SILK.offer().sample();
    site.contact = "test";
    site.chat = "chat";
    site.domain = "example.test";
    site.paymentRef = "ref";
    var preview = SiteMapper.preview(site);
    assertNull(preview.contact());
    assertNull(preview.chat());
    assertNull(preview.domain());
    assertNull(preview.paymentRef());
    assertEquals("ref", SiteMapper.management(site).paymentRef());
  }
}
