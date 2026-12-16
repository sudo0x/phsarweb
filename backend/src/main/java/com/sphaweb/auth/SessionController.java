package com.sphaweb.auth;

import java.security.Principal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class SessionController {
  record Session(String username, String csrf) {}

  @GetMapping("/api/session")
  Session session(Principal user, CsrfToken token) {
    return new Session(user == null ? "" : user.getName(), token.getToken());
  }
}
