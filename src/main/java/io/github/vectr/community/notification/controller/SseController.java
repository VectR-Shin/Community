package io.github.vectr.community.notification.controller;

import io.github.vectr.community.config.security.oauth2.user.CustomOidcUser;
import io.github.vectr.community.notification.service.SseConnectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequiredArgsConstructor
public class SseController {

    private final SseConnectionService sseConnectionService;

    // SSE 연결 생성
    @GetMapping(
            value = "/notifications/subscribe",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public SseEmitter subscribe(
            @AuthenticationPrincipal CustomOidcUser principal
    ) {
        return sseConnectionService.subscribe(
                principal.getMemberId()
        );
    }
}