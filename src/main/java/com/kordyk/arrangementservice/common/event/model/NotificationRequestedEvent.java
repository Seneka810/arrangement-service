package com.kordyk.arrangementservice.common.event.model;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record NotificationRequestedEvent(
        List<UUID> memberIds,
        List<Event> event
) {
    public record Event(
            Instant scheduledFor,
            String summary,
            Topic topic
    ) {
    }

    public enum Topic {
        SIGNIFICANT,
        MARKETING_CAMPAIGN
    }
}

