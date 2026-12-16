package com.sphaweb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@ConfigurationPropertiesScan
@SpringBootApplication
public class SphaWeb {
  public static void main(String[] args) {
    SpringApplication.run(SphaWeb.class, args);
  }
}
