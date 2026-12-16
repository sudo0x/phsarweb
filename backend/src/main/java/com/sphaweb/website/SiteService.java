package com.sphaweb.website;

import static com.sphaweb.website.Site.Status.*;
import static com.sphaweb.website.SiteAccess.*;
import static org.springframework.http.HttpStatus.*;

import com.sphaweb.website.SiteDtos.Change;
import com.sphaweb.website.SiteDtos.Edit;
import com.sphaweb.website.SiteDtos.Settings;
import java.security.Principal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class SiteService {
  private final Sites sites;
  private final SiteHistory history;
  private final ImageRepository images;

  SiteService(Sites sites, SiteHistory history, ImageRepository images) {
    this.sites = sites;
    this.history = history;
    this.images = images;
  }

  @Transactional
  void approve(UUID id, long version) {
    var s = sites.findById(id).orElseThrow(SiteAccess::missing);
    check(s, version);
    if (s.status != DRAFT) throw new ResponseStatusException(CONFLICT, "INVALID_SITE_STATE");
    transition(s, APPROVED, "buyer");
  }

  @Transactional
  void edit(String slug, Principal user, Edit edit) {
    var s = locked(sites, slug, user);
    check(s, edit.version());
    if (s.status == PENDING || s.status == SUSPENDED)
      throw new ResponseStatusException(CONFLICT, "INVALID_SITE_STATE");
    s.design.validate(edit.content());
    images.checkReferences(s, edit.content());
    s.content = edit.content();
    history.record(s, user.getName(), "EDIT");
    if (s.status == APPROVED) transition(s, DRAFT, user.getName());
  }

  @Transactional
  void update(String slug, Change change) {
    var s = sites.findBySlug(slug).orElseThrow(SiteAccess::missing);
    check(s, change.version());
    var next = change.status();
    boolean allowed =
        switch (s.status) {
          case PENDING -> next == DRAFT;
          case DRAFT -> next == DRAFT;
          case APPROVED, SUSPENDED -> next == LIVE;
          case LIVE -> next == SUSPENDED || next == LIVE;
        };
    if (!allowed) throw new ResponseStatusException(CONFLICT, "INVALID_SITE_STATE");
    if (s.status == PENDING) {
      if (change.reference() == null || change.reference().isBlank())
        throw new ResponseStatusException(BAD_REQUEST);
      s.paymentRef = change.reference().strip();
    }
    if (s.status == APPROVED)
      s.renewal = LocalDate.now(ZoneId.of("Asia/Phnom_Penh")).plusMonths(s.monthly == 0 ? 12 : 1);
    s.chat = change.chat();
    transition(s, next, "staff");
  }

  @Transactional
  void settings(String slug, Settings form) {
    var site = sites.findBySlug(slug).orElseThrow(SiteAccess::missing);
    SiteAccess.check(site, form.version());
    site.domain = form.domain() == null ? null : form.domain().toLowerCase(Locale.ROOT);
    site.contact = form.contact().strip();
    if (site.renewal != null && form.renewal() != null) site.renewal = form.renewal();
    history.record(site, "staff", "SETTINGS");
  }

  private void transition(Site site, Site.Status status, String actor) {
    site.status = status;
    history.record(site, actor, status.name());
  }
}
