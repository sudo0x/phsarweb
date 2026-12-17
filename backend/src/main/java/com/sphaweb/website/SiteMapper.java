package com.sphaweb.website;

import com.sphaweb.catalog.Catalog;
import com.sphaweb.website.SiteDtos.Management;
import com.sphaweb.website.SiteDtos.PublicView;
import com.sphaweb.website.SiteDtos.Purchase;
import java.util.List;

final class SiteMapper {
  private SiteMapper() {}

  static Catalog.Content initialContent(Purchase purchase) {
    var sample = purchase.design().offer().sample();
    return new Catalog.Content(
        purchase.name(),
        "",
        "",
        "",
        "",
        sample.color(),
        sample.cover(),
        null,
        List.of(),
        List.of());
  }

  static PublicView view(Site s) {
    return new PublicView(s.slug, s.design, s.content.visible(), s.version);
  }

  static Management management(Site s) {
    return new Management(
        s.id,
        new PublicView(s.slug, s.design, s.content, s.version),
        s.contact,
        s.status,
        s.setup,
        s.monthly,
        s.renewal,
        s.paymentRef,
        s.chat,
        s.domain,
        s.version);
  }

  static Management preview(Site s) {
    return new Management(
        s.id, view(s), null, s.status, s.setup, s.monthly, s.renewal, null, null, null, s.version);
  }
}
