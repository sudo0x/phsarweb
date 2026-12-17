package com.sphaweb.website;

import com.sphaweb.catalog.Catalog;
import com.sphaweb.common.Results;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class StaffDirectory {
  private final JdbcTemplate db;

  StaffDirectory(JdbcTemplate db) {
    this.db = db;
  }

  record Entry(
      UUID id,
      String name,
      String slug,
      Catalog design,
      String contact,
      Site.Status status,
      String domain,
      LocalDate renewal,
      int setup,
      int monthly,
      String paymentRef,
      long version) {}

  record Totals(long verifiedSetup, long liveMonthly, long liveSites, long pendingSites) {}

  Totals totals() {
    return db.queryForObject(
        """
        select coalesce(sum(setup) filter(where payment_ref is not null),0),
               coalesce(sum(monthly) filter(where status='LIVE'),0),
               count(*) filter(where status='LIVE'), count(*) filter(where status='PENDING')
        from site
        """,
        (r, i) -> new Totals(r.getLong(1), r.getLong(2), r.getLong(3), r.getLong(4)));
  }

  enum Scope {
    ALL,
    ATTENTION,
    SUBSCRIPTIONS
  }

  Results<Entry> search(
      String query, Site.Status status, Scope scope, List<Catalog> designs, int page, int size) {
    Results.validate(page, size);
    String filter = status == null ? "" : status.name();
    var entries =
        db.query(
            """
          select id,content->>'name' as name,slug,design,contact,status,domain,renewal,setup,monthly,payment_ref,version
          from site
          where (?='' or status=?)
            and case ?
              when 'ATTENTION' then status in ('PENDING','DRAFT','APPROVED')
                   or renewal <= (now() at time zone 'Asia/Phnom_Penh')::date
              when 'SUBSCRIPTIONS' then renewal is not null
              else true end
            and (strpos(lower(concat_ws(' ',content->>'name',slug,design,contact,domain,payment_ref)),lower(?))>0
                 or design = any(string_to_array(?, ',')))
          order by created desc,id desc limit ? offset ?
""",
            (r, i) ->
                new Entry(
                    r.getObject("id", UUID.class),
                    r.getString("name"),
                    r.getString("slug"),
                    Catalog.valueOf(r.getString("design")),
                    r.getString("contact"),
                    Site.Status.valueOf(r.getString("status")),
                    r.getString("domain"),
                    r.getObject("renewal", LocalDate.class),
                    r.getInt("setup"),
                    r.getInt("monthly"),
                    r.getString("payment_ref"),
                    r.getLong("version")),
            filter,
            filter,
            scope.name(),
            query.strip(),
            String.join(",", designs.stream().map(Catalog::name).toList()),
            size + 1,
            page * size);
    return new Results<>(entries.stream().limit(size).toList(), page, size, entries.size() > size);
  }
}
