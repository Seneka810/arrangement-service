package com.kordyk.arrangementservice.common.scheduler;

import com.kordyk.arrangementservice.common.event.handler.NotificationEventHandler;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;

@Component
public class KafkaEventScheduler {

    private final NotificationEventHandler notificationEventHandler;

    public KafkaEventScheduler(
            final NotificationEventHandler notificationEventHandler) {
        this.notificationEventHandler = notificationEventHandler;
    }

    @Scheduled(cron =
            "${app.scheduler.notification-interval-events}",
            zone = "UTC")
    public void sendNotificationEvent()
            throws ExecutionException, InterruptedException {
        notificationEventHandler.notifyMembersOfScheduledMeets();
    }
}
