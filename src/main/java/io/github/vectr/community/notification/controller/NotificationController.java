package io.github.vectr.community.notification.controller;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.config.security.oauth2.user.CustomOidcUser;
import io.github.vectr.community.notification.api.NotificationCommandService;
import io.github.vectr.community.notification.api.NotificationQueryService;
import io.github.vectr.community.notification.dto.NotificationResponseDTO;
import io.github.vectr.community.notification.dto.NotificationUnreadCountResponseDTO;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationCommandService notificationCommandService;
    private final NotificationQueryService notificationQueryService;

    @GetMapping("/notifications")
    public PageResponseDTO<NotificationResponseDTO> getMyNotifications(
            @AuthenticationPrincipal CustomOidcUser principal,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size
    ) {
        return notificationQueryService.getMyNotifications(
                principal.getMemberId(),
                page, size
        );
    }

    // 읽지 않은 알림 개수 조회
    @GetMapping("/notifications/unread-count")
    public NotificationUnreadCountResponseDTO getUnreadCount(
            @AuthenticationPrincipal CustomOidcUser principal
    ) {
        return notificationQueryService.getUnreadCount(
                principal.getMemberId()
        );
    }

    // 알림 읽음 처리
    @PatchMapping("/notifications/{notificationId}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markAsRead(
            @AuthenticationPrincipal CustomOidcUser principal,
            @PathVariable @Positive Long notificationId
    ) {
        notificationCommandService.readNotification(
                principal.getMemberId(),
                notificationId
        );
    }

    // 전체 알림 읽음 처리
    @PatchMapping("/notifications/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void readAllNotifications(
            @AuthenticationPrincipal CustomOidcUser principal
    ) {
        notificationCommandService.readAllNotifications(
                principal.getMemberId()
        );
    }
}
