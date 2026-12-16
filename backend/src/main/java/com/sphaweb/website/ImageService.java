package com.sphaweb.website;

import static com.sphaweb.website.ImageRepository.*;

import com.sphaweb.website.ImageCodec.Photo;
import java.security.Principal;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ImageService {
  private final Sites sites;
  private final ImageRepository images;

  ImageService(Sites sites, ImageRepository images) {
    this.sites = sites;
    this.images = images;
  }

  @Transactional
  String store(String slug, Principal user, Photo photo) {
    var site = SiteAccess.locked(sites, slug, user);
    if (site.status == Site.Status.PENDING || site.status == Site.Status.SUSPENDED)
      throw SiteAccess.missing();
    var id = UUID.randomUUID();
    images.store(site, id, photo);
    return PREFIX + id;
  }

  Photo read(UUID id, UUID review, Principal user) {
    var site = sites.findById(images.owner(id)).orElseThrow(SiteAccess::missing);
    boolean editor =
        user != null && (site.slug.equals(user.getName()) || "staff".equals(user.getName()));
    boolean preview =
        site.id.equals(review)
            && (site.status == Site.Status.DRAFT || site.status == Site.Status.APPROVED);
    if (!editor
        && (!(preview || site.status == Site.Status.LIVE)
            || !references(site.content).contains(PREFIX + id))) throw SiteAccess.missing();

    return images.load(id);
  }
}
