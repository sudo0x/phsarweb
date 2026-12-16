package com.sphaweb.website;

import jakarta.persistence.LockModeType;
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

  @Query("select s.secret from Site s where s.slug = :slug")
  Optional<String> ownerHash(String slug);
}
