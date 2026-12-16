package com.sphaweb;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.persistence.Entity;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;

class ArchitectureTest {
  @Test
  void controllersKeepPersistenceAndTransactionsOutOfHttpHandlers() throws Exception {
    var scan = new ClassPathScanningCandidateComponentProvider(false);
    scan.addIncludeFilter(new AnnotationTypeFilter(RestController.class));
    var controllers = scan.findCandidateComponents("com.sphaweb");
    assertFalse(controllers.isEmpty());
    for (var bean : controllers) {
      Class<?> type = Class.forName(bean.getBeanClassName());
      assertFalse(type.isAnnotationPresent(Transactional.class), type.getName());
      for (var field : type.getDeclaredFields()) {
        assertFalse(
            JdbcTemplate.class.isAssignableFrom(field.getType())
                || JpaRepository.class.isAssignableFrom(field.getType()),
            field.toString());
      }
      for (var method : type.getDeclaredMethods()) {
        assertFalse(method.isAnnotationPresent(Transactional.class), method.toString());
        assertFalse(method.getReturnType().isAnnotationPresent(Entity.class), method.toString());
      }
    }
  }
}
