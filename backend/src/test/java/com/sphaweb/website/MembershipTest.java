package com.sphaweb.website;

import static org.junit.jupiter.api.Assertions.*;

import com.sphaweb.DatabaseTest;
import com.sphaweb.catalog.Catalog;
import com.sphaweb.catalog.PageBlock;
import java.security.Principal;
import java.util.List;
import java.util.UUID;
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
  void galleryPhotosAreScopedAndLayoutSurvivesInventoryChanges() {
    for (var slug : List.of("first", "second")) {
      controller.buy(new SiteDtos.Purchase(
          slug, Catalog.LOTUS, "Demo", "same", slug + "-password", null, null));
      controller.update(slug, new SiteDtos.Change(0L, Site.Status.DRAFT, slug, null));
    }
    sites.flush();
    var photo = new ImageCodec.Photo("image/png", new byte[] {1, 2});
    var path = images.store("first", owner, photo);
    var image = UUID.fromString(path.substring(ImageRepository.PREFIX.length()));
    var menu = new PageBlock(UUID.randomUUID(), PageBlock.Kind.MENU, null, null, null, null);
    var gallery = new PageBlock(
        UUID.randomUUID(), PageBlock.Kind.GALLERY, "Photos", "", List.of(path), null);
    var hero = new PageBlock(UUID.randomUUID(), PageBlock.Kind.HERO, null, null, null, null);
    var layout = List.of(menu, gallery, hero);
    var content = new Catalog.Content(
        "Demo", "", "", "", "", "#123456", "/images/coffee.jpg", null, List.of(), List.of(), layout, Catalog.Theme.FOREST);
    controller.edit("first", owner, new SiteDtos.Edit(1L, content));
    sites.flush();
    var site = sites.findBySlug("first").orElseThrow();
    site.replaceProducts(Catalog.LOTUS.offer().sample().products());
    sites.flush();
    assertEquals(Catalog.Theme.FOREST, controller.preview(site.id()).site().content().theme());
    assertEquals(layout, controller.preview(site.id()).site().content().layout());
    assertArrayEquals(photo.body(), images.read(image, site.id(), null).body());
    assertThrows(ResponseStatusException.class, () ->
        controller.edit("second", () -> "second", new SiteDtos.Edit(1L, content)));
  }

  @Test
  void hiddenSectionsAndTheirUploadsStayPrivateDuringReviewAndAfterLaunch() {
    var receipt =
        controller.buy(
            new SiteDtos.Purchase(
                "first", Catalog.STONE, "Demo", "same", "first-password", null, null));
    controller.update("first", new SiteDtos.Change(0L, Site.Status.DRAFT, "example", null));
    sites.flush();
    var photo = new ImageCodec.Photo("image/png", new byte[] {1, 2});
    var path = images.store("first", owner, photo);
    var image = UUID.fromString(path.substring(ImageRepository.PREFIX.length()));
    var hidden = new Catalog.Section("Private", "", path, true, true);
    var content =
        new Catalog.Content(
            "Demo", "", "", "", "", "#123456", "/images/coffee.jpg", null, List.of(),
            List.of(hidden));
    controller.edit("first", owner, new SiteDtos.Edit(1L, content));
    sites.flush();
    assertEquals(content, controller.detail("first", owner).site().content());
    assertTrue(controller.preview(receipt.id()).site().content().sections().isEmpty());
    assertThrows(ResponseStatusException.class, () -> images.read(image, receipt.id(), null));
    controller.approve(receipt.id(), 2L);
    sites.flush();
    controller.update("first", new SiteDtos.Change(3L, Site.Status.LIVE, null, null));
    sites.flush();
    assertTrue(controller.live("first").content().sections().isEmpty());
    assertThrows(ResponseStatusException.class, () -> images.read(image, null, null));
    assertArrayEquals(photo.body(), images.read(image, null, owner).body());
  }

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
