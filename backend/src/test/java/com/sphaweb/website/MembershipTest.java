package com.sphaweb.website;

import static org.junit.jupiter.api.Assertions.*;

import com.sphaweb.DatabaseTest;
import com.sphaweb.catalog.Catalog;
import java.security.Principal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

@DatabaseTest
class MembershipTest {
  @Autowired SiteController controller;
  @Autowired MembershipService service;
  @Autowired Sites sites;
  @Autowired ImageService images;
  @Autowired JdbcTemplate db;
  final Principal owner = () -> "first";

  @Test
  void linksAreDirectionalIdempotentAndNonTransitive() {
    for (String slug : new String[] {"first", "second", "third"}) {
      controller.buy(
          new SiteDtos.Purchase(
              slug, Catalog.LOTUS, "Demo", "same", slug + "-password", null, null));
    }
    service.link(() -> "second", "second", "third", "third-password");
    for (int i = 0; i < 2; i++) service.link(owner, "first", "second", "second-password");
    assertEquals(2, controller.list(owner).size());
    assertEquals("second", controller.detail("second", owner).site().slug());
    assertThrows(ResponseStatusException.class, () -> controller.detail("third", owner));
    assertEquals(1, controller.list(() -> "third").size());
    assertFalse(sites.manages("second", "first"));
    assertEquals("second", SiteAccess.locked(sites, "second", owner).slug());
    assertThrows(ResponseStatusException.class, () -> SiteAccess.owned(sites, "third", owner));
    assertEquals(
        2,
        db.queryForObject(
            "select count(*) from site_event where status='OWNER_LINKED'", Integer.class));
  }

  @Test
  void onlyMembersCanReadUnpublishedUploads() {
    for (String slug : new String[] {"first", "second", "third"}) {
      controller.buy(
          new SiteDtos.Purchase(
              slug, Catalog.LOTUS, "Demo", "same", slug + "-password", null, null));
    }
    controller.update("second", new SiteDtos.Change(0L, Site.Status.DRAFT, "example", null));
    service.link(owner, "first", "second", "second-password");
    var photo = new ImageCodec.Photo("image/png", new byte[] {1, 2});
    var path = images.store("second", owner, photo);
    var id = java.util.UUID.fromString(path.substring(ImageRepository.PREFIX.length()));
    assertArrayEquals(photo.body(), images.read(id, null, owner).body());
    assertThrows(ResponseStatusException.class, () -> images.read(id, null, () -> "third"));
    assertThrows(ResponseStatusException.class, () -> images.read(id, null, null));
  }

  @Test
  void rejectsMissingProofAndManagedSites() {
    controller.buy(
        new SiteDtos.Purchase(
            "first", Catalog.LOTUS, "Demo", "same", "first-password", null, null));
    controller.buy(
        new SiteDtos.Purchase(
            "other", Catalog.LOTUS, "Demo", "same", "other-password", null, null));
    controller.buy(
        new SiteDtos.Purchase("amour", Catalog.WEDDING, "Demo", "same", null, null, null));
    assertTrue(sites.ownerHash("amour").isEmpty());
    for (String slug : new String[] {"amour", "other", "staff", "missing"}) {
      assertThrows(
          ResponseStatusException.class,
          () -> service.link(owner, "first", slug, "first-password"));
    }
    assertThrows(
        ResponseStatusException.class,
        () -> service.link(owner, "other", "other", "other-password"));
    assertThrows(
        ResponseStatusException.class,
        () -> service.link(() -> "staff", "staff", "other", "other-password"));
    assertEquals(1, controller.list(owner).size());
  }
}
