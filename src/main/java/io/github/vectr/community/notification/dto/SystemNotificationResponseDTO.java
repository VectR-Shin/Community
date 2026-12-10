package io.github.vectr.community.notification.dto;

import io.github.vectr.community.notification.entity.SystemNotification;

import java.time.Instant;

public record SystemNotificationResponseDTO(
        long systemNotificationId,
        long senderId,
        String senderNickname,
        boolean senderWithdrawn,
        String content,
        Instant createdAt
) {
    public static SystemNotificationResponseDTO from(
            SystemNotification notification,
            String senderNickname,
            boolean senderWithdrawn
    ) {
        return new SystemNotificationResponseDTO(
                notification.getId(),
                notification.getSenderId(),
                senderNickname,
                senderWithdrawn,
                notification.getContent(),
                notification.getCreatedAt()
        );
    }
}