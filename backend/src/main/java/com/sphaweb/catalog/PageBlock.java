package com.sphaweb.catalog;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Core blocks reference existing content. Optional blocks own only text and gallery photos. */
public record PageBlock(
    @NotNull UUID id,
    @NotNull Kind kind,
    @Size(max = 90) String title,
    @Size(max = 800) String text,
    @Size(max = 8) List<@NotNull @Size(max = 500)
        @Pattern(regexp = "(https://[^\\s]+|/images/[a-z]+[.]jpg|/api/public/images/[a-f0-9-]{36})")
        String> photos,
    Boolean hidden,
    @Valid Appearance appearance) {
  public PageBlock(UUID id, Kind kind, String title, String text, List<String> photos,
      Boolean hidden) {
    this(id, kind, title, text, photos, hidden, null);
  }

  public enum Face { SERIF, SANS }
  public enum Alignment { LEFT, CENTER, RIGHT }
  public enum Spacing { COMPACT, RELAXED }
  public enum SizePreset { SMALL, LARGE }

  public record Breakpoint(
      Alignment alignment, Spacing spacing, SizePreset size, @Min(1) @Max(2) Integer columns) {}

  public record Appearance(
      Face face,
      Alignment alignment,
      Spacing spacing,
      SizePreset size,
      @Pattern(regexp = "#[a-fA-F0-9]{6}") String ink,
      Boolean border,
      @Min(1) @Max(3) Integer columns,
      @Valid Breakpoint tablet,
      @Valid Breakpoint mobile) {
    public Appearance(Face face, Alignment alignment, Spacing spacing, SizePreset size,
        String ink, Boolean border, Integer columns) {
      this(face, alignment, spacing, size, ink, border, columns, null, null);
    }

    private void validateColumns(Kind kind) {
      boolean grid = kind == Kind.MENU || kind == Kind.STORIES || kind == Kind.GALLERY;
      if (!grid && (columns != null || (tablet != null && tablet.columns() != null))) throw invalid();
      // Keep product actions and story text full-width on small screens.
      if (mobile != null && mobile.columns() != null && kind != Kind.GALLERY) throw invalid();
    }
  }

  public enum Kind {
    HERO, MENU, STORIES, ABOUT, GALLERY, REVIEW, CONTACT, MAP, FOOTER
  }

  public PageBlock {
    if (photos == null) photos = List.of();
  }

  static void validate(Catalog design, List<PageBlock> layout) {
    if (layout == null) return;
    var ids = new HashSet<UUID>();
    var required = new HashSet<>(List.of(Kind.HERO, design.hasSections() ? Kind.STORIES : Kind.MENU));
    if (design == Catalog.WEDDING) throw invalid();
    for (var block : layout) {
      if (!ids.add(block.id()) || (block.kind() != Kind.GALLERY && !block.photos().isEmpty()))
        throw invalid();
      if (block.appearance() != null) block.appearance().validateColumns(block.kind());
      switch (block.kind()) {
        case HERO, MENU, STORIES -> {
          if (!required.remove(block.kind()) || Boolean.TRUE.equals(block.hidden())
              || block.title() != null || block.text() != null) throw invalid();
        }
        default -> {
          if (block.title() == null || block.title().isBlank()) throw invalid();
        }
      }
    }
    if (!required.isEmpty()) throw invalid();
  }

  private static ResponseStatusException invalid() {
    return new ResponseStatusException(HttpStatus.BAD_REQUEST);
  }
}
