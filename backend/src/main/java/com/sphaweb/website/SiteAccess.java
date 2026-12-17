package com.sphaweb.website;

import static org.springframework.http.HttpStatus.*;

import java.security.Principal;
import org.springframework.web.server.ResponseStatusException;

public final class SiteAccess {
  private SiteAccess() {}

  public static Site owned(Sites sites, String slug, Principal user) {
    if (!manages(sites, slug, user)) throw missing();
    return sites.findBySlug(slug).orElseThrow(SiteAccess::missing);
  }

  static Site locked(Sites sites, String slug, Principal user) {
    if (!manages(sites, slug, user)) throw missing();
    return sites.lockBySlug(slug).orElseThrow(SiteAccess::missing);
  }

  static boolean manages(Sites sites, String slug, Principal user) {
    return user != null && ("staff".equals(user.getName()) || sites.manages(user.getName(), slug));
  }

  public static void check(Site s, long version) {
    if (s.version() != version) throw new ResponseStatusException(CONFLICT, "STALE_VERSION");
  }

  public static ResponseStatusException missing() {
    return new ResponseStatusException(NOT_FOUND);
  }
}
