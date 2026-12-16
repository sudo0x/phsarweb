package com.sphaweb.notification;

import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class Notifications {
  private final Alerts alerts;
  private final NotificationQueue queue;

  Notifications(Alerts alerts, NotificationQueue queue) {
    this.alerts = alerts;
    this.queue = queue;
  }

  public void purchase(UUID siteId) {
    if (alerts.staffEnabled()) queue.add(siteId, null);
  }

  public void order(UUID siteId, UUID orderId, String chat) {
    if (alerts.enabled(chat)) queue.add(siteId, orderId);
  }
}
