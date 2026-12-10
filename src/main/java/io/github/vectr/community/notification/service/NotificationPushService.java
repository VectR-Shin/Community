package io.github.vectr.community.notification.service;

import io.github.vectr.community.notification.dto.NotificationResponseDTO;
import io.github.vectr.community.notification.repository.SseEmitterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationPushService {

    private final SseEmitterRepository sseEmitterRepository;

    // 특정 회원의 모든 SSE 연결에 알림 전송
    public void push(
            Long receiverId,
            NotificationResponseDTO notification
    ) {
        Map<String, SseEmitter> emitters =
                sseEmitterRepository.findAllByMemberId(receiverId);

        emitters.forEach((emitterId, emitter) ->
                send(receiverId, emitterId, emitter, notification)
        );
    }

    // 개별 SSE 연결에 알림 전송
    private void send(
            Long receiverId,
            String emitterId,
            SseEmitter emitter,
            NotificationResponseDTO notification
    ) {
        try {
            emitter.send(
                    SseEmitter.event()
                            .id(Long.toString(notification.notificationId()))
                            .name("notification")
                            .data(notification, MediaType.APPLICATION_JSON)
            );
        } catch (IOException e) {
            sseEmitterRepository.delete(receiverId, emitterId);

            log.debug(
                    "알림 전송 실패: receiverId={}, emitterId={}",
                    receiverId, emitterId, e
            );
        } catch (IllegalStateException e) {
            sseEmitterRepository.delete(receiverId, emitterId);
            emitter.completeWithError(e);

            log.warn(
                    "SSE 이벤트 처리 실패: receiverId={}, emitterId={}",
                    receiverId, emitterId, e
            );
        }
    }
}