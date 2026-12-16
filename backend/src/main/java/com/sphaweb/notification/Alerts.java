package com.sphaweb.notification;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sphaweb.common.PilotSettings;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
class Alerts {
  private final HttpClient client =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
  private final ObjectMapper mapper;
  private final String token, staff;

  Alerts(ObjectMapper mapper, PilotSettings settings) {
    this.mapper = mapper;
    this.token = settings.telegramBotToken();
    this.staff = settings.telegramStaffChat();
  }

  boolean staff(String slug) {
    return send(staff, "New website request: " + slug);
  }

  boolean configured() {
    return !token.isBlank();
  }

  boolean enabled(String chat) {
    return configured() && chat != null && !chat.isBlank();
  }

  boolean staffEnabled() {
    return enabled(staff);
  }

  boolean send(String chat, String message) {
    if (!enabled(chat)) return false;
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
    } catch (java.io.IOException | IllegalArgumentException ignored) {
      // Orders stay visible for manual retry.
    }
    return false;
  }
}
