package com.sphaweb.website;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class MembershipRepository {
  private final JdbcTemplate db;

  MembershipRepository(JdbcTemplate db) {
    this.db = db;
  }

  // Grant only the original business, never memberships acquired through another link.
  boolean link(String login, String slug) {
    return db.update(
            """
            insert into owner_membership(account_id,business_id)
            select recipient.id, b.id from customer_account recipient
            join customer_account founder on founder.login=?
            join business b on b.founder_id=founder.id
            join business_site bs on bs.business_id=b.id
            join site s on s.id=bs.site_id and s.slug=founder.login and s.design <> 'WEDDING'
            where recipient.login=?
            on conflict do nothing
            """,
            slug,
            login)
        == 1;
  }
}
