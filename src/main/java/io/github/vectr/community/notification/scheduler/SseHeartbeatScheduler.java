package io.github.vectr.community.notification.scheduler;

import io.github.vectr.community.notification.repository.SseEmitterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class SseHeartbeatScheduler {

    private final SseEmitterRepository sseEmitterRepository;

    // 모든 SSE 연결에 Heartbeat 전송
    @Scheduled(fixedDelayString = "${community.notification.sse.heartbeat-interval}")
    public void sendHeartbeat() {
        Map<Long, Map<String, SseEmitter>> emitters =
                sseEmitterRepository.findAll();

        emitters.forEach((memberId, memberEmitters) ->
                memberEmitters.forEach((emitterId, emitter) ->
                        send(memberId, emitterId, emitter)
                )
        );
    }

    // 개별 SSE 연결에 Heartbeat 전송
    private void send(
            Long memberId,
            String emitterId,
            SseEmitter emitter
    ) {
        try {
            emitter.send(
                    SseEmitter.event()
                            .comment("heartbeat")
            );

            log.info(
                    "SSE Heartbeat 전송: memberId={}, emitterId={}",
                    memberId, emitterId
            );
        } catch (IOException e) {
            sseEmitterRepository.delete(memberId, emitterId);

            log.debug(
                    "SSE Heartbeat 전송 실패: memberId={}, emitterId={}",
                    memberId, emitterId, e
            );
        } catch (IllegalStateException e) {
            sseEmitterRepository.delete(memberId, emitterId);
            emitter.completeWithError(e);

            log.warn(
                    "SSE Heartbeat 처리 실패: memberId={}, emitterId={}",
                    memberId, emitterId, e
            );
        }
    }
}