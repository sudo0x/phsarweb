package com.sphaweb.website;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class MembershipService {
  private final Sites sites;
  private final MembershipRepository memberships;
  private final PasswordEncoder encoder;
  private final SiteHistory history;
  private final String dummyHash;

  MembershipService(
      Sites sites, MembershipRepository memberships, PasswordEncoder encoder, SiteHistory history) {
    this.sites = sites;
    this.memberships = memberships;
    this.encoder = encoder;
    this.history = history;
    dummyHash = encoder.encode(java.util.UUID.randomUUID().toString());
  }

  @Transactional
  void link(Principal user, String expectedLogin, String slug, String password) {
    String login = user.getName();
    if ("staff".equals(login)
        || !login.equals(expectedLogin)
        || password.getBytes(StandardCharsets.UTF_8).length > 72) throw SiteAccess.missing();
    var hash = sites.ownerHash(slug);
    if (!encoder.matches(password, hash.orElse(dummyHash)) || hash.isEmpty())
      throw SiteAccess.missing();
    if (memberships.link(login, slug)) {
      history.record(SiteAccess.owned(sites, slug, user), login, "OWNER_LINKED");
    } else if (!sites.manages(login, slug)) {
      throw SiteAccess.missing();
    }
  }
}
