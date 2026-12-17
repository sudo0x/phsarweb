package com.sphaweb.catalog;

import static com.sphaweb.catalog.PageBlock.Kind.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class PageBlockTest {
  PageBlock block(PageBlock.Kind kind) {
    return new PageBlock(UUID.randomUUID(), kind, null, null, null, false);
  }

  @Test
  void styleIsBoundedAndColumnsOnlyApplyToGrids() {
    var style = new PageBlock.Appearance(null, null, null, null, "#abcdef", true, 2);
    var banner = new PageBlock(UUID.randomUUID(), HERO, null, null, null, false, style);
    assertThrows(ResponseStatusException.class, () ->
        PageBlock.validate(Catalog.CAFE, List.of(banner, block(MENU))));
    var menu = new PageBlock(UUID.randomUUID(), MENU, null, null, null, false, style);
    PageBlock.validate(Catalog.CAFE, List.of(block(HERO), menu));
    try (var factory = jakarta.validation.Validation.buildDefaultValidatorFactory()) {
      var invalid = new PageBlock.Appearance(null, null, null, null, "red;background:url(x)", true, 4);
      var bad = new PageBlock(menu.id(), MENU, null, null, null, false, invalid);
      assertEquals(2, factory.getValidator().validate(bad).size());
      assertTrue(factory.getValidator().validate(menu).isEmpty());
    }
  }

  @Test
  void deviceColumnsRespectGridAndScreenLimits() {
    var two = new PageBlock.Breakpoint(null, null, null, 2);
    var style = new PageBlock.Appearance(null, null, null, null, null, null, 3, two, two);
    var gallery = new PageBlock(UUID.randomUUID(), GALLERY, "Photos", null, null, false, style);
    var menu = new PageBlock(UUID.randomUUID(), MENU, null, null, null, false, style);
    PageBlock.validate(Catalog.CAFE, List.of(block(HERO), block(MENU), gallery));
    assertThrows(ResponseStatusException.class,
        () -> PageBlock.validate(Catalog.CAFE, List.of(block(HERO), menu)));
    var three = new PageBlock.Breakpoint(null, null, null, 3);
    var invalid = new PageBlock.Appearance(null, null, null, null, null, null, null, three, null);
    try (var factory = jakarta.validation.Validation.buildDefaultValidatorFactory()) {
      assertEquals(1, factory.getValidator().validate(invalid).size());
    }
  }

  @Test
  void layoutOptionsRespectSectionAndTemplateCapabilities() {
    var banner = new PageBlock.Appearance(null, null, null, null, null, null, null, null, null,
        PageBlock.Variant.OVERLAY, null, "Message us");
    var cards = new PageBlock.Appearance(null, null, null, null, null, null, null, null, null,
        PageBlock.Variant.SIDE_CARD, PageBlock.ImageRatio.SQUARE, null);
    var hero = new PageBlock(UUID.randomUUID(), HERO, null, null, null, false, banner);
    var menu = new PageBlock(UUID.randomUUID(), MENU, null, null, null, false, cards);
    PageBlock.validate(Catalog.CAFE, List.of(hero, menu));
    PageBlock.validate(Catalog.SHOP, List.of(hero, menu));
    assertThrows(ResponseStatusException.class,
        () -> PageBlock.validate(Catalog.CRUMB, List.of(hero, menu)));
    for (var style : List.of(banner, cards)) {
      var gallery = new PageBlock(UUID.randomUUID(), GALLERY, "Photos", null, null, false, style);
      assertThrows(ResponseStatusException.class,
          () -> PageBlock.validate(Catalog.CAFE, List.of(hero, menu, gallery)));
    }
    var longLabel = new PageBlock.Appearance(null, null, null, null, null, null, null, null, null,
        null, null, "x".repeat(41));
    try (var factory = jakarta.validation.Validation.buildDefaultValidatorFactory()) {
      assertEquals(1, factory.getValidator().validate(longLabel).size());
    }
  }

  @Test
  void managedWeddingCannotOverrideTheme() {
    var sample = Catalog.WEDDING.offer().sample();
    var changed = new Catalog.Content("Test", "", "", "", "", sample.color(), sample.cover(), null,
        List.of(), List.of(), null, Catalog.Theme.CLAY);
    assertThrows(ResponseStatusException.class, () -> Catalog.WEDDING.validate(changed));
  }

  @Test
  void coreModulesAreUniqueAndDesignScoped() {
    var hero = block(HERO);
    var menu = block(MENU);
    var layout = List.of(menu, hero);
    PageBlock.validate(Catalog.CAFE, layout);
    PageBlock.validate(Catalog.STONE, List.of(block(STORIES), hero));
    PageBlock.validate(Catalog.WEDDING, null);
    for (var design : List.of(Catalog.STONE, Catalog.WEDDING))
      assertThrows(ResponseStatusException.class, () -> PageBlock.validate(design, layout));
    for (var invalid : List.of(
        List.of(hero), List.of(hero, menu, block(MENU)), List.of(hero, menu, block(STORIES)),
        List.of(hero, new PageBlock(hero.id(), MENU, null, null, null, null)),
        List.of(hero, new PageBlock(menu.id(), MENU, null, null, null, true))))
      assertThrows(ResponseStatusException.class, () -> PageBlock.validate(Catalog.CAFE, invalid));
  }
}
