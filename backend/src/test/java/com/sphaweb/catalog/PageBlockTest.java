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
