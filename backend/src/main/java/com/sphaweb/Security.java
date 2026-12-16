package com.sphaweb;

import java.security.Principal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@Configuration
@RestController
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
      var site =
          sites
              .findBySlug(username)
              .filter(s -> s.secret != null)
              .orElseThrow(() -> new UsernameNotFoundException("Unknown account"));
      return User.withUsername(site.slug).password(site.secret).roles("OWNER").build();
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

  record Session(String username, String csrf) {}

  @GetMapping("/api/session")
  Session session(Principal user, CsrfToken token) {
    return new Session(user == null ? "" : user.getName(), token.getToken());
  }
}
