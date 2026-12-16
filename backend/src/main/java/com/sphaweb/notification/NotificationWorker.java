package com.sphaweb.notification;

import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@EnableScheduling
@ConditionalOnProperty(
    name = "phsarweb.delivery.enabled",
    havingValue = "true",
    matchIfMissing = true)
class NotificationWorker {
  private final NotificationQueue queue;
  private final Alerts alerts;

  NotificationWorker(NotificationQueue queue, Alerts alerts) {
    this.queue = queue;
    this.alerts = alerts;
  }

  @Scheduled(fixedDelayString = "${phsarweb.delivery.delay-ms:5000}")
  void deliver() {
    if (!alerts.configured()) return;
    for (int i = 0; i < 10; i++) {
      var next = queue.claim();
      if (next.isEmpty()) return;
      var job = next.get();
      boolean sent =
          job.orderId() == null
              ? alerts.staff(job.slug())
              : alerts.send(
                  job.chat(),
                  "Order " + job.orderId() + " for " + job.slug() + " — open your dashboard");
      queue.finish(job, sent);
      if (!sent)
        LoggerFactory.getLogger(NotificationWorker.class)
            .warn("Telegram delivery failed on attempt {}", job.attempts());
    }
  }
}
