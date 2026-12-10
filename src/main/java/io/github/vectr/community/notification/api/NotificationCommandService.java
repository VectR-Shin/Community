package io.github.vectr.community.notification.api;

import io.github.vectr.community.notification.dto.NotificationCreateRequestDTO;
import io.github.vectr.community.notification.dto.SystemNotificationCreateRequestDTO;

import java.util.List;

public interface NotificationCommandService {

    // 특정 사용자의 모든 수신 알림 삭제
    void deleteAllNotificationByReceiverId(Long receiverId);

    // 단건 알림 생성
    void createNotification(Long receiverId, NotificationCreateRequestDTO request);

    // Bulk 알림 생성
    void createBulkNotifications(List<Long> receiverIds, NotificationCreateRequestDTO request);

    // 시스템 알림 생성
    void broadcast(Long senderId, SystemNotificationCreateRequestDTO request);

    // 알림 읽음 처리
    void readNotification(Long memberId, Long notificationId);

    // 전체 알림 읽음 처리
    void readAllNotifications(Long memberId);
}
