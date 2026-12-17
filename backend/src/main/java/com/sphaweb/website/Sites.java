package com.sphaweb.website;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface Sites extends JpaRepository<Site, UUID> {
  Optional<Site> findBySlug(String slug);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select s from Site s where s.slug = :slug")
  Optional<Site> lockBySlug(String slug);

  @Query(
      value = "select password_hash from customer_account where login = :slug",
      nativeQuery = true)
  Optional<String> ownerHash(String slug);

  @Query(
      value = "select exists(select 1 from owner_site where login=:login and slug=:slug)",
      nativeQuery = true)
  boolean manages(String login, String slug);

  @Query(
      value =
          """
          select s.* from site s join owner_site o on o.site_id=s.id
          where o.login=:login order by s.created desc, s.id desc
          """,
      nativeQuery = true)
  List<Site> managedBy(String login);
}
