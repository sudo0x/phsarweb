package com.sphaweb.auth;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.sphaweb.website.Sites;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class StaffTest {
  @Test
  void repeatStaffLoginSurvivesCredentialErasure() {
    var encoder = new BCryptPasswordEncoder(4);
    var users = new Security().users(mock(Sites.class), encoder, "test password");
    ((User) users.loadUserByUsername("staff")).eraseCredentials();
    assertTrue(encoder.matches("test password", users.loadUserByUsername("staff").getPassword()));
  }
}
