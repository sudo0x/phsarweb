package com.sphaweb.auth;

import com.sphaweb.website.Sites;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class Security {
  @Bean
  BCryptPasswordEncoder encoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  UserDetailsService users(
      Sites sites, BCryptPasswordEncoder encoder, @Value("${STAFF_PASSWORD}") String password) {
    if (password.isBlank()) throw new IllegalArgumentException("STAFF_PASSWORD is required");
    var staffHash = encoder.encode(password);
    return username -> {
      if ("staff".equals(username))
        return User.withUsername("staff").password(staffHash).roles("STAFF").build();
      var hash =
          sites
              .ownerHash(username)
              .orElseThrow(() -> new UsernameNotFoundException("Unknown account"));
      return User.withUsername(username).password(hash).roles("OWNER").build();
    };
  }

  @Bean
  SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    return http.authorizeHttpRequests(
            a ->
                a.requestMatchers("/api/staff/**")
                    .hasRole("STAFF")
                    .requestMatchers("/api/manage/**")
                    .authenticated()
                    .requestMatchers(
                        "/api/public/**",
                        "/api/session",
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/error")
                    .permitAll()
                    .anyRequest()
                    .denyAll())
        .formLogin(
            f ->
                f.loginProcessingUrl("/api/login")
                    .successHandler((req, res, auth) -> res.setStatus(204))
                    .failureHandler((req, res, e) -> res.setStatus(401)))
        .logout(
            l ->
                l.logoutUrl("/api/logout")
                    .logoutSuccessHandler((req, res, auth) -> res.setStatus(204)))
        .exceptionHandling(e -> e.authenticationEntryPoint((req, res, ex) -> res.setStatus(401)))
        .build();
  }
}
