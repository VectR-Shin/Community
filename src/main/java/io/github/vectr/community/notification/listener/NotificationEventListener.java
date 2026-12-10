package io.github.vectr.community.notification.listener;

import io.github.vectr.community.notification.dto.NotificationResponseDTO;
import io.github.vectr.community.notification.entity.Notification;
import io.github.vectr.community.notification.event.NotificationCreatedEvent;
import io.github.vectr.community.notification.repository.NotificationRepository;
import io.github.vectr.community.notification.service.NotificationPushService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

@Component
@RequiredArgsConstructor
public class NotificationEventListener {

    private final NotificationRepository notificationRepository;
    private final NotificationPushService notificationPushService;

    // 알림 생성 이벤트 처리
    // chunk 로 쪼개서 처리
    @Async("notificationExecutor")
    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void handleNotificationCreated(
            NotificationCreatedEvent event
    ) {
        List<Long> notificationIds = event.notificationIds();

        int chunkSize = 1000;

        for (int i = 0; i < notificationIds.size(); i += chunkSize) {
            List<Long> chunk = notificationIds.subList(
                    i,
                    Math.min(i + chunkSize, notificationIds.size())
            );

            List<Notification> notifications =
                    notificationRepository.findAllById(chunk);

            for (Notification notification : notifications) {
                notificationPushService.push(
                        notification.getReceiverId(),
                        toResponseDTO(notification)
                );
            }
        }
    }

    // 알림 응답 DTO 변환
    private NotificationResponseDTO toResponseDTO(
            Notification notification
    ) {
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