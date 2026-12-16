package com.sphaweb;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
class Alerts {
  private final HttpClient client =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
  private final ObjectMapper mapper;
  private final String token, staff;

  Alerts(
      ObjectMapper mapper,
      @Value("${TELEGRAM_BOT_TOKEN:}") String token,
      @Value("${TELEGRAM_STAFF_CHAT:}") String staff) {
    this.mapper = mapper;
    this.token = token;
    this.staff = staff;
  }

  void staff(String slug) {
    send(staff, "New website request: " + slug);
  }

  boolean send(String chat, String message) {
    if (token.isBlank() || chat == null || chat.isBlank()) return false;
    try {
      var body = mapper.writeValueAsString(Map.of("chat_id", chat, "text", message));
      var req =
          HttpRequest.newBuilder(
                  URI.create("https://api.telegram.org/bot" + token + "/sendMessage"))
              .timeout(Duration.ofSeconds(4))
              .header("Content-Type", "application/json")
              .POST(HttpRequest.BodyPublishers.ofString(body))
              .build();
      return client.send(req, HttpResponse.BodyHandlers.discarding()).statusCode() == 200;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    } catch (java.io.IOException ignored) {
      // Orders stay visible for manual retry.
    }
    return false;
  }
}
