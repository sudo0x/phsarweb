package com.sphaweb.website;

import static org.springframework.http.HttpStatus.*;

import com.sphaweb.catalog.Catalog;
import com.sphaweb.catalog.ListingRepository;
import com.sphaweb.common.PilotSettings;
import com.sphaweb.notification.Notifications;
import com.sphaweb.website.SiteDtos.Purchase;
import com.sphaweb.website.SiteDtos.Receipt;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class PurchaseService {
  private final String khqr;
  private final Sites sites;
  private final PasswordEncoder encoder;
  private final ListingRepository listings;
  private final Notifications notifications;

  PurchaseService(
      Sites sites,
      PasswordEncoder encoder,
      ListingRepository listings,
      Notifications notifications,
      PilotSettings settings) {
    this.sites = sites;
    this.encoder = encoder;
    this.listings = listings;
    this.notifications = notifications;
    this.khqr = settings.khqrUrl();
  }

  @Transactional
  Receipt buy(Purchase request) {
    if ("staff".equals(request.slug()))
      throw new ResponseStatusException(CONFLICT, "SLUG_UNAVAILABLE");
    var s = new Site();
    s.slug = request.slug();
    s.contact = request.contact();
    s.design = request.design();
    if (s.design != Catalog.WEDDING) {
      if (request.password() == null
          || request.password().isBlank()
          || request.password().length() < 10
          || request.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
        throw new ResponseStatusException(BAD_REQUEST);
      s.secret = encoder.encode(request.password());
    }
    s.content = SiteMapper.initialContent(request);
    var listing = listings.active(s.design);
    s.setup = listing.setup();
    s.monthly = listing.monthly();
    if ((request.setup() != null && request.setup() != s.setup)
        || (request.monthly() != null && request.monthly() != s.monthly))
      throw new ResponseStatusException(CONFLICT, "PRICE_CHANGED");
    sites.saveAndFlush(s);
    notifications.purchase(s.id);
    return new Receipt(s.id, khqr);
  }
}
