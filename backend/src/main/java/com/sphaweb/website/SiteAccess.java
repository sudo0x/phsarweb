package com.sphaweb.website;

import static org.springframework.http.HttpStatus.*;

import java.security.Principal;
import org.springframework.web.server.ResponseStatusException;

public final class SiteAccess {
  private SiteAccess() {}

  public static Site owned(Sites sites, String slug, Principal user) {
    checkOwner(slug, user);
    return sites.findBySlug(slug).orElseThrow(SiteAccess::missing);
  }

  static Site locked(Sites sites, String slug, Principal user) {
    checkOwner(slug, user);
    return sites.lockBySlug(slug).orElseThrow(SiteAccess::missing);
  }

  private static void checkOwner(String slug, Principal user) {
    if (!"staff".equals(user.getName()) && !slug.equals(user.getName())) throw missing();
  }

  public static void check(Site s, long version) {
    if (s.version() != version) throw new ResponseStatusException(CONFLICT, "STALE_VERSION");
  }

  public static ResponseStatusException missing() {
    return new ResponseStatusException(NOT_FOUND);
  }
}
