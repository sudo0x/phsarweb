package com.sphaweb.catalog;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
class CatalogService {
  private final ListingRepository listings;

  CatalogService(ListingRepository listings) {
    this.listings = listings;
  }

  List<Listing> all() {
    return listings.all();
  }

  List<Catalog.Offer> active() {
    return all().stream().filter(Listing::active).map(ListingMapper::offer).toList();
  }

  void update(Listing listing) {
    if (listing.design() == null || (listing.design().monthly == 0) != (listing.monthly() == 0))
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_PLAN");
    if (!listings.update(listing))
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "LISTING_NOT_FOUND");
  }

  void create(Catalog design) {
    listings.create(design);
  }

  void remove(Catalog design) {
    if (!listings.remove(design))
      throw new ResponseStatusException(HttpStatus.CONFLICT, "LISTING_NOT_REMOVABLE");
  }
}
