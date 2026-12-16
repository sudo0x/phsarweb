package com.sphaweb;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest(
    properties = {
      "spring.datasource.url=${TEST_POSTGRES_URL}",
      "spring.datasource.password=${TEST_POSTGRES_PASSWORD}",
      "STAFF_PASSWORD=test-only",
      "TELEGRAM_BOT_TOKEN=",
      "TELEGRAM_STAFF_CHAT="
    })
@EnabledIfEnvironmentVariable(
    named = "TEST_POSTGRES_URL",
    matches = "jdbc:postgresql://.+/phsarweb_test")
@Transactional
class PostgresTest {
  @Autowired SiteController controller;
  @Autowired JdbcTemplate db;
  @Autowired jakarta.persistence.EntityManager em;

  @Test
  void staffCannotPublishBeforeApproval() {
    var slug = "demo-" + UUID.randomUUID();
    var receipt =
        controller.buy(
            new SiteController.Purchase(slug, Catalog.WEDDING, "Demo", "Demo", null, 19, 0), "");
    var id = receipt.id();
    var draft = new SiteController.Change(0L, Site.Status.DRAFT, slug, null);
    controller.update(slug, draft);
    em.flush();
    long version = controller.preview(id).version();
    assertThrows(
        ResponseStatusException.class,
        () ->
            controller.update(
                slug, new SiteController.Change(version, Site.Status.LIVE, null, null)));
  }

  @Test
  void editAfterApprovalRequiresAnotherReview() {
    var slug = "demo-" + UUID.randomUUID();
    var id =
        controller
            .buy(
                new SiteController.Purchase(slug, Catalog.WEDDING, "Demo", "Demo", null, 19, 0), "")
            .id();
    controller.update(slug, new SiteController.Change(0L, Site.Status.DRAFT, slug, null));
    em.flush();
    controller.approve(id, 1L);
    em.flush();
    controller.edit(
        slug, () -> "staff", new SiteController.Edit(2L, Catalog.WEDDING.offer().sample()));
    assertEquals(Site.Status.DRAFT, controller.preview(id).status());
    assertEquals(
        4, db.queryForObject("select count(*) from site_event where site_id=?", Integer.class, id));
  }
}
