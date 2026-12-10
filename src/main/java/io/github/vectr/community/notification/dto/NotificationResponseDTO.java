package io.github.vectr.community.notification.dto;

import io.github.vectr.community.notification.entity.Notification;
import io.github.vectr.community.notification.enums.NotificationActionType;
import io.github.vectr.community.notification.enums.NotificationTargetType;

import java.time.Instant;

public record NotificationResponseDTO(
        long notificationId,
        Long boardId,
        NotificationActionType actionType,
        String content,
        boolean isRead,
        NotificationTargetType targetType,
        Long targetId,
        Instant createdAt
) {
    public static NotificationResponseDTO from(Notification notification) {
        return new NotificationResponseDTO(
                notification.getId(),
                notification.getBoardId(),
                notification.getNotificationActionType(),
                notification.getContent(),
                notification.isRead(),
                notification.getNotificationTargetType(),
                notification.getTargetId(),
                notification.getCreatedAt()
        );
    }
}
