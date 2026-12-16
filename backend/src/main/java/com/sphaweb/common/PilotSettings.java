package com.sphaweb.common;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("pilot")
public record PilotSettings(String khqrUrl, String telegramBotToken, String telegramStaffChat) {
  @Override
  public String toString() {
    return "PilotSettings[redacted]";
  }
}
