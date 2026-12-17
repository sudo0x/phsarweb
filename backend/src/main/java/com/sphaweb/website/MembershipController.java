package com.sphaweb.website;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.security.Principal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
class MembershipController {
  private final MembershipService service;

  MembershipController(MembershipService service) {
    this.service = service;
  }

  record Link(
      @NotBlank @Size(max = 48) String expectedLogin,
      @NotBlank @Pattern(regexp = "[a-z][a-z0-9-]{2,47}") String slug,
      @NotBlank @Size(max = 64) String password) {}

  @PostMapping("/api/manage/memberships")
  void link(Principal user, @Valid @RequestBody Link request) {
    service.link(user, request.expectedLogin(), request.slug(), request.password());
  }
}
