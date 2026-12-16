package com.sphaweb.catalog;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class CatalogController {
  private final CatalogService service;

  CatalogController(CatalogService service) {
    this.service = service;
  }

  @GetMapping("/staff/templates")
  List<Listing> listings() {
    return service.all();
  }

  @GetMapping("/public/catalog")
  List<Catalog.Offer> catalog() {
    return service.active();
  }

  @PostMapping("/staff/templates/{design}")
  void create(@PathVariable Catalog design) {
    service.create(design);
  }

  @DeleteMapping("/staff/templates/{design}")
  void remove(@PathVariable Catalog design) {
    service.remove(design);
  }

  @PutMapping("/staff/templates")
  void price(@Valid @RequestBody Listing offer) {
    service.update(offer);
  }
}
