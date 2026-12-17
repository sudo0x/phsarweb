package com.sphaweb.catalog;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public enum Catalog {
  CAFE(39, 3),
  WEDDING(19, 0),
  SHOP(59, 5),
  LOTUS(69, 5),
  KROCH(59, 5),
  GARDEN(59, 5),
  DRIP(39, 3),
  CLOUD(39, 3),
  NOIR(69, 5),
  DROP(69, 5),
  SILK(29, 0),
  STONE(59, 5),
  PULSE(59, 5),
  LENS(39, 3),
  INK(39, 3),
  CRUMB(59, 5),
  LAKE(59, 5);

  public boolean acceptsOrders() {
    return switch (this) {
      case SHOP, LOTUS, KROCH, GARDEN, NOIR, DROP, CRUMB -> true;
      default -> false;
    };
  }

  boolean hasSections() {
    return switch (this) {
      case SILK, STONE, PULSE, LENS, INK, LAKE -> true;
      default -> false;
    };
  }

  public record Section(
      @NotBlank @Size(max = 90) String title,
      @NotNull @Size(max = 300) String text,
      @Pattern(regexp = "(https://[^\\s]+|/images/[a-z]+[.]jpg|/api/public/images/[a-f0-9-]{36})")
          @NotNull
          @Size(max = 500)
          String image,
      Boolean hidden,
      Boolean featured) {
    public Section(String title, String text, String image) {
      this(title, text, image, null, null);
    }
  }

  public record Product(
      @NotNull UUID id,
      @NotBlank @Size(max = 80) String name,
      @NotBlank @Size(max = 40) String category,
      @NotNull @Positive @Digits(integer = 6, fraction = 2) BigDecimal price,
      @Pattern(regexp = "(https://[^\\s]+|/images/[a-z]+[.]jpg|/api/public/images/[a-f0-9-]{36})")
          @NotNull
          @Size(max = 500)
          String image,
      boolean available,
      @Min(0) @Max(1000000) Integer stock,
      Boolean hidden,
      Boolean featured) {
    public Product(UUID id, String name, String category, BigDecimal price, String image,
        boolean available, Integer stock) {
      this(id, name, category, price, image, available, stock, null, null);
    }

    public boolean orderable() {
      return available && !Boolean.TRUE.equals(hidden);
    }
  }

  public enum Theme { FOREST, CLAY, INDIGO }

  public record Content(
      @NotBlank @Size(max = 90) String name,
      @NotNull @Size(max = 500) String description,
      @NotNull @Size(max = 100) String location,
      @NotNull @Size(max = 80) String hours,
      @Pattern(regexp = "[A-Za-z0-9_]{0,32}") @NotNull String telegram,
      @Pattern(regexp = "#[a-fA-F0-9]{6}") @NotNull String color,
      @Pattern(regexp = "(https://[^\\s]+|/images/[a-z]+[.]jpg|/api/public/images/[a-f0-9-]{36})")
          @NotNull
          @Size(max = 500)
          String cover,
      @Pattern(regexp = "/api/public/images/[a-f0-9-]{36}") String logo,
      @NotNull @Size(max = 100) List<@NotNull @Valid Product> products,
      @Size(max = 32) List<@NotNull @Valid Section> sections,
      @Size(max = 24) List<@NotNull @Valid PageBlock> layout,
      Theme theme) {
    public Content(String name, String description, String location, String hours,
        String telegram, String color, String cover, String logo, List<Product> products,
        List<Section> sections, List<PageBlock> layout) {
      this(name, description, location, hours, telegram, color, cover, logo, products, sections, layout, null);
    }

    public Content(String name, String description, String location, String hours,
        String telegram, String color, String cover, String logo, List<Product> products,
        List<Section> sections) {
      this(name, description, location, hours, telegram, color, cover, logo, products, sections, null);
    }

    public Content visible() {
      return new Content(
          name, description, location, hours, telegram, color, cover, logo,
          products.stream().filter(p -> !Boolean.TRUE.equals(p.hidden())).toList(),
          sections.stream().filter(s -> !Boolean.TRUE.equals(s.hidden())).toList(),
          layout == null ? null : layout.stream().filter(b -> !Boolean.TRUE.equals(b.hidden())).toList(), theme);
    }

    public Content {
      // V1 and V2 site JSON predate editable sections.
      if (sections == null) sections = List.of();
    }
  }

  public record Offer(Catalog design, int setup, int monthly, Content sample) {}

  final int setup, monthly;

  Catalog(int setup, int monthly) {
    this.setup = setup;
    this.monthly = monthly;
  }

  static Product item(String name, String category, String price, String image) {
    return new Product(
        UUID.randomUUID(),
        name,
        category,
        new BigDecimal(price),
        "/images/" + image + ".jpg",
        true,
        null);
  }

  public Offer offer() {
    Content sample =
        switch (this) {
          case CAFE ->
              new Content(
                  "Moka",
                  "Good coffee, slow mornings.",
                  "BKK1, Phnom Penh",
                  "7 AM – 6 PM",
                  "",
                  "#493329",
                  "/images/coffee.jpg",
                  null,
                  List.of(
                      item("House latte", "Coffee", "2.50", "latte"),
                      item("Chocolate cake", "Bakery", "3.00", "cake")),
                  List.of());
          case WEDDING ->
              new Content(
                  "Dara & Sopheak",
                  "Together with our families, we invite you to celebrate our wedding.",
                  "Phnom Penh, Cambodia",
                  "18 December 2027 · 5 PM",
                  "",
                  "#785749",
                  "/images/wedding.jpg",
                  null,
                  List.of(),
                  List.of());
          case SHOP ->
              new Content(
                  "Forma",
                  "The everyday collection",
                  "Toul Kork, Phnom Penh",
                  "9 AM – 8 PM",
                  "",
                  "#252923",
                  "/images/model.jpg",
                  null,
                  List.of(
                      item("Classic tee", "Apparel", "15", "shirt"),
                      item("Leather bag", "Accessories", "35", "bag")),
                  List.of());
          default -> DesignSamples.forDesign(this);
        };
    return new Offer(this, setup, monthly, sample);
  }

  public void validate(Content content) {
    if (this == WEDDING && content.theme() != null)
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
    PageBlock.validate(this, content.layout());
    var products = content.products();
    if (((this == WEDDING || hasSections()) && !products.isEmpty())
        || (!hasSections() && !content.sections().isEmpty())
        || (!acceptsOrders() && products.stream().anyMatch(p -> p.stock() != null))
        || products.stream().map(Product::id).distinct().count() != products.size())
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
  }
}
