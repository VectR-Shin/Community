package io.github.vectr.community.notification.service;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.notification.api.NotificationQueryService;
import io.github.vectr.community.notification.dto.NotificationResponseDTO;
import io.github.vectr.community.notification.dto.NotificationUnreadCountResponseDTO;
import io.github.vectr.community.notification.entity.Notification;
import io.github.vectr.community.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationQueryServiceImpl implements NotificationQueryService {

    private final NotificationRepository notificationRepository;

    // 내가 수신한 알림 목록 조회
    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<NotificationResponseDTO> getMyNotifications(
            Long memberId, int page, int size
    ) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("id")
                )
        );

        Page<Notification> notifications =
                notificationRepository.findAllByReceiverId(
                        memberId,
                        pageable
                );

        Page<NotificationResponseDTO> content =
                notifications.map(NotificationResponseDTO::from);

        return PageResponseDTO.from(content);
    }

    // 읽지 않은 알림 개수 조회
    @Override
    @Transactional(readOnly = true)
    public NotificationUnreadCountResponseDTO getUnreadCount(Long memberId) {
        long unreadCount = notificationRepository
                .countUnreadByReceiverId(memberId);

        return new NotificationUnreadCountResponseDTO(unreadCount);
    }
}
