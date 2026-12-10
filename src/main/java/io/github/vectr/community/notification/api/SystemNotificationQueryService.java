package io.github.vectr.community.notification.api;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.notification.dto.SystemNotificationResponseDTO;
import io.github.vectr.community.notification.dto.SystemNotificationSearchRequestDTO;

public interface SystemNotificationQueryService {
    // 시스템 알림 목록 조회 및 검색
    PageResponseDTO<SystemNotificationResponseDTO> searchSystemNotifications(
            SystemNotificationSearchRequestDTO request,
            int page,
            int size
    );
}
