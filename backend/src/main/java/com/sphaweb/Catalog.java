package com.sphaweb;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

enum Catalog {
  CAFE(39, 3),
  WEDDING(19, 0),
  SHOP(59, 5);

  record Product(
      @NotNull UUID id,
      @NotBlank @Size(max = 80) String name,
      @NotBlank @Size(max = 40) String category,
      @NotNull @Positive @Digits(integer = 6, fraction = 2) BigDecimal price,
      @Pattern(regexp = "(https://[^\\s]+|/images/[a-z]+[.]jpg|/api/public/images/[a-f0-9-]{36})")
          @NotNull
          @Size(max = 500)
          String image,
      boolean available,
      @Min(0) @Max(1000000) Integer stock) {}

  record Content(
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
      @NotNull @Size(max = 100) List<@NotNull @Valid Product> products) {}

  record Offer(Catalog design, int setup, int monthly, Content sample) {}

  final int setup, monthly;

  Catalog(int setup, int monthly) {
    this.setup = setup;
    this.monthly = monthly;
  }

  private Product item(String name, String category, String price, String image) {
    return new Product(
        UUID.randomUUID(),
        name,
        category,
        new BigDecimal(price),
        "/images/" + image + ".jpg",
        true,
        null);
  }

  Offer offer() {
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
                      item("Chocolate cake", "Bakery", "3.00", "cake")));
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
                      item("Leather bag", "Accessories", "35", "bag")));
        };
    return new Offer(this, setup, monthly, sample);
  }

  void validate(Content content) {
    var products = content.products();
    if ((this == WEDDING && !products.isEmpty())
        || products.stream().map(Product::id).distinct().count() != products.size())
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
  }
}
