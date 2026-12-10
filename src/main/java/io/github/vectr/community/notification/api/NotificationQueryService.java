package io.github.vectr.community.notification.api;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.notification.dto.NotificationResponseDTO;
import io.github.vectr.community.notification.dto.NotificationUnreadCountResponseDTO;

import java.util.List;

public interface NotificationQueryService {
    // 내가 수신한 알림 목록 조회
    PageResponseDTO<NotificationResponseDTO> getMyNotifications(
            Long memberId, int page, int size
    );

    // 내가 안 읽은 알림 개수 조회
    NotificationUnreadCountResponseDTO getUnreadCount(Long memberId);
}