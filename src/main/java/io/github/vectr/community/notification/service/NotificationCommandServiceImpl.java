package io.github.vectr.community.notification.service;

import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.log.api.LogCommandService;
import io.github.vectr.community.log.enums.LogActionType;
import io.github.vectr.community.log.enums.LogActorRole;
import io.github.vectr.community.log.enums.LogTargetType;
import io.github.vectr.community.member.api.service.user.UserQueryService;
import io.github.vectr.community.notification.api.NotificationCommandService;
import io.github.vectr.community.notification.dto.NotificationCreateRequestDTO;
import io.github.vectr.community.notification.dto.SystemNotificationCreateRequestDTO;
import io.github.vectr.community.notification.entity.Notification;
import io.github.vectr.community.notification.entity.SystemNotification;
import io.github.vectr.community.notification.enums.NotificationActionType;
import io.github.vectr.community.notification.enums.NotificationTargetType;
import io.github.vectr.community.notification.event.NotificationCreatedEvent;
import io.github.vectr.community.notification.exception.NotificationErrorCode;
import io.github.vectr.community.notification.repository.NotificationRepository;
import io.github.vectr.community.notification.repository.SystemNotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationCommandServiceImpl implements NotificationCommandService {

    private final NotificationRepository notificationRepository;
    private final SystemNotificationRepository systemNotificationRepository;

    private final UserQueryService userQueryService;
    private final LogCommandService logCommandService;

    private final ApplicationEventPublisher eventPublisher;

    // 특정 사용자의 모든 수신 알림 삭제
    @Override
    @Transactional
    public void deleteAllNotificationByReceiverId(Long receiverId) {
        notificationRepository.deleteAllByReceiverId(receiverId);
    }

    // 단건 알림 생성
    @Override
    @Transactional
    public void createNotification(
            Long receiverId,
            NotificationCreateRequestDTO request
    ) {
        Notification notification = createEntity(receiverId, request);

        notificationRepository.save(notification);

        eventPublisher.publishEvent(
                new NotificationCreatedEvent(
                        List.of(notification.getId())
                )
        );
    }

    // Bulk 알림 생성
    @Override
    @Transactional
    public void createBulkNotifications(
            List<Long> receiverIds,
            NotificationCreateRequestDTO request
    ) {
        if (receiverIds.isEmpty()) {
            return;
        }

        List<Notification> notifications = receiverIds.stream()
                .distinct()
                .map(receiverId -> createEntity(receiverId, request))
                .toList();

        List<Notification> savedNotifications =
                notificationRepository.saveAll(notifications);

        List<Long> notificationIds = savedNotifications.stream()
                .map(Notification::getId)
                .toList();

        eventPublisher.publishEvent(
                new NotificationCreatedEvent(notificationIds)
        );
    }

    // 시스템 알림 생성 + 로그 생성
    @Override
    @Transactional
    public void broadcast(
            Long senderId,
            SystemNotificationCreateRequestDTO request
    ) {
        // 1. 사용자 유효성 검증
        userQueryService.validateUser(senderId);

        // 2. 시스템 알림 발송 이력 저장
        SystemNotification systemNotification =
                new SystemNotification(
                        senderId,
                        request.content()
                );

        systemNotification
                = systemNotificationRepository.save(systemNotification);

        // 3. 알림 수신 대상 조회
        List<Long> receiverIds =
                userQueryService.findAllActiveUserIds();

        // 4. 다건 알림 생성
        createBulkNotifications(
                receiverIds,
                new NotificationCreateRequestDTO(
                        null,
                        NotificationActionType.BROADCAST,
                        request.content(),
                        NotificationTargetType.SYSTEM_NOTIFICATION,
                        systemNotification.getId()
                )
        );

        // 5. 로그 생성
        logCommandService.createLog(
                senderId,
                LogActorRole.ADMIN,
                null,
                systemNotification.getId(),
                LogTargetType.SYSTEM_NOTIFICATION,
                LogActionType.SEND,
                "시스템 알림 전송"
        );
    }

    // 알림 읽음 처리
    @Override
    @Transactional
    public void readNotification(Long memberId, Long notificationId) {
        int updatedCount = notificationRepository.readNotification(
                notificationId,
                memberId
        );

        if (updatedCount == 0) {
            if (!notificationRepository.existsByIdAndReceiverId(
                    notificationId, memberId
            )) {
                throw new BusinessException(
                        NotificationErrorCode.NOTIFICATION_NOT_FOUND
                );
            }
        }
    }

    // 전체 알림 읽음 처리
    @Override
    @Transactional
    public void readAllNotifications(Long memberId) {
        notificationRepository.readAllNotifications(memberId);
    }

    // 알림 엔티티 생성
    private Notification createEntity(
            Long receiverId,
            NotificationCreateRequestDTO request
    ) {
        return new Notification(
                receiverId,
                request.boardId(),
                request.actionType(),
                request.content(),
                request.targetType(),
                request.targetId(),
                false
        );
    }
}
