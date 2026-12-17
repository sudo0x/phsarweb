package com.sphaweb.website;

import static com.sphaweb.website.Site.Status.*;
import static com.sphaweb.website.SiteAccess.*;

import com.sphaweb.website.SiteDtos.Management;
import com.sphaweb.website.SiteDtos.PublicView;
import java.security.Principal;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
class SiteQueries {
  private final Sites sites;
  private final SiteHistory history;

  SiteQueries(Sites sites, SiteHistory history) {
    this.sites = sites;
    this.history = history;
  }

  PublicView live(String slug) {
    var site =
        sites.findBySlug(slug).filter(s -> s.status == LIVE).orElseThrow(SiteAccess::missing);
    history.countView(site.id);
    return SiteMapper.view(site);
  }

  Management preview(UUID id) {
    return SiteMapper.preview(sites.findById(id).orElseThrow(SiteAccess::missing));
  }

  Management detail(String slug, Principal user) {
    return SiteMapper.management(owned(sites, slug, user));
  }

  List<Management> list(Principal user) {
    if ("staff".equals(user.getName()))
      return sites.findAll(Sort.by("created", "id").descending()).stream()
          .map(SiteMapper::management)
          .toList();
    return sites.managedBy(user.getName()).stream().map(SiteMapper::management).toList();
  }

  List<SiteHistory.Activity> activity() {
    return history.recent();
  }

  SiteHistory.Stats stats(String slug, Principal user) {
    return history.stats(owned(sites, slug, user).id);
  }
}
