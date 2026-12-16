package com.sphaweb;

import java.lang.annotation.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(
    properties = {
      "spring.datasource.url=${TEST_POSTGRES_URL}",
      "spring.datasource.password=${TEST_POSTGRES_PASSWORD}",
      "STAFF_PASSWORD=test-only",
      "phsarweb.delivery.enabled=false",
      "TELEGRAM_BOT_TOKEN=",
      "TELEGRAM_STAFF_CHAT="
    })
@EnabledIfEnvironmentVariable(
    named = "TEST_POSTGRES_URL",
    matches = "jdbc:postgresql://.+/phsarweb_test")
@Transactional
public @interface DatabaseTest {}
