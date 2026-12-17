package com.sphaweb.website;

import com.sphaweb.website.SiteDtos.Change;
import com.sphaweb.website.SiteDtos.Edit;
import com.sphaweb.website.SiteDtos.Management;
import com.sphaweb.website.SiteDtos.PublicView;
import com.sphaweb.website.SiteDtos.Purchase;
import com.sphaweb.website.SiteDtos.Receipt;
import com.sphaweb.website.SiteDtos.Settings;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class SiteController {
  private final SiteService service;
  private final SiteQueries queries;
  private final PurchaseService purchases;

  SiteController(SiteService service, SiteQueries queries, PurchaseService purchases) {
    this.service = service;
    this.queries = queries;
    this.purchases = purchases;
  }

  @PostMapping("/public/purchases")
  Receipt buy(@Valid @RequestBody Purchase request) {
    return purchases.buy(request);
  }

  @GetMapping("/public/sites/{slug}")
  PublicView live(@PathVariable String slug) {
    return queries.live(slug);
  }

  @GetMapping("/public/preview/{id}")
  Management preview(@PathVariable UUID id) {
    return queries.preview(id);
  }

  @PostMapping("/public/preview/{id}/approve")
  void approve(@PathVariable UUID id, @RequestParam long version) {
    service.approve(id, version);
  }

  @GetMapping("/manage/sites")
  List<Management> list(Principal user) {
    return queries.list(user);
  }

  @GetMapping("/manage/sites/{slug}/detail")
  Management detail(@PathVariable String slug, Principal user) {
    return queries.detail(slug, user);
  }

  @PutMapping("/manage/sites/{slug}")
  void edit(@PathVariable String slug, Principal user, @Valid @RequestBody Edit edit) {
    service.edit(slug, user, edit);
  }

  @PostMapping("/staff/{slug}")
  void update(@PathVariable String slug, @Valid @RequestBody Change change) {
    service.update(slug, change);
  }

  @PutMapping("/staff/{slug}/settings")
  void settings(@PathVariable String slug, @RequestBody @Valid Settings form) {
    service.settings(slug, form);
  }

  @GetMapping("/staff/activity")
  List<SiteHistory.Activity> activity() {
    return queries.activity();
  }

  @GetMapping("/manage/{slug}/stats")
  SiteHistory.Stats stats(@PathVariable String slug, Principal user) {
    return queries.stats(slug, user);
  }
}
