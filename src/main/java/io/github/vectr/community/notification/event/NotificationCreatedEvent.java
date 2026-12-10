package io.github.vectr.community.notification.event;

import java.util.List;

public record NotificationCreatedEvent(
        List<Long> notificationIds
) {
    public NotificationCreatedEvent {
        notificationIds = List.copyOf(notificationIds);
    }
}