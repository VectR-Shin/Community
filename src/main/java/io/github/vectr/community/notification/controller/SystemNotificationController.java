package io.github.vectr.community.notification.controller;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.config.security.oauth2.user.CustomOidcUser;
import io.github.vectr.community.notification.api.NotificationCommandService;
import io.github.vectr.community.notification.api.SystemNotificationQueryService;
import io.github.vectr.community.notification.dto.SystemNotificationCreateRequestDTO;
import io.github.vectr.community.notification.dto.SystemNotificationResponseDTO;
import io.github.vectr.community.notification.dto.SystemNotificationSearchRequestDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class SystemNotificationController {

    private final NotificationCommandService notificationCommandService;
    private final SystemNotificationQueryService systemNotificationQueryService;

    // 전체 사용자에게 시스템 알림 전송
    @PostMapping("/admin/system-notifications/broadcast")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void broadcastSystemNotification(
            @AuthenticationPrincipal CustomOidcUser principal,
            @RequestBody @Valid SystemNotificationCreateRequestDTO request
    ) {
        notificationCommandService.broadcast(
                principal.getMemberId(),
                request
        );
    }

    // 시스템 알림 목록 조회 및 검색
    @GetMapping("/admin/system-notifications")
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponseDTO<SystemNotificationResponseDTO> searchSystemNotifications(
            @ModelAttribute @Valid SystemNotificationSearchRequestDTO request,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        return systemNotificationQueryService.searchSystemNotifications(
                request,
                page,
                size
        );
    }
}