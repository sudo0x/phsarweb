package com.sphaweb;

import static org.springframework.http.HttpStatus.*;

import java.security.Principal;
import org.springframework.web.server.ResponseStatusException;

final class SiteAccess {
  private SiteAccess() {}

  static Site owned(Sites sites, String slug, Principal user) {
    if (!"staff".equals(user.getName()) && !slug.equals(user.getName())) throw missing();
    return sites.findBySlug(slug).orElseThrow(SiteAccess::missing);
  }

  static void check(Site s, long version) {
    if (s.version != version) throw new ResponseStatusException(CONFLICT);
  }

  static ResponseStatusException missing() {
    return new ResponseStatusException(NOT_FOUND);
  }
}
