package com.sphaweb.catalog;

import java.sql.ResultSet;
import java.sql.SQLException;

final class ListingMapper {
  private ListingMapper() {}

  static Catalog.Offer offer(Listing listing) {
    var design = listing.design();
    return new Catalog.Offer(design, listing.setup(), listing.monthly(), design.offer().sample());
  }

  static Listing fromRow(ResultSet r, int row) throws SQLException {
    return new Listing(
        Catalog.valueOf(r.getString("design")),
        r.getInt("setup"),
        r.getInt("monthly"),
        r.getBoolean("active"));
  }
}
