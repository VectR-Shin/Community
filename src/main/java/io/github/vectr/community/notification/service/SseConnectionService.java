package io.github.vectr.community.notification.service;

import io.github.vectr.community.notification.repository.SseEmitterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Duration;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SseConnectionService {

    private final SseEmitterRepository sseEmitterRepository;

    @Value("${community.notification.sse.timeout}")
    private Duration sseTimeout;

    // SSE 연결 생성
    public SseEmitter subscribe(Long memberId) {

        String emitterId = UUID.randomUUID().toString();

        SseEmitter emitter = new SseEmitter(sseTimeout.toMillis());

        // 연결 종료 시
        emitter.onCompletion(() -> {
            sseEmitterRepository.delete(memberId, emitterId);

            log.info("SSE completed: memberId={}, emitterId={}",
                    memberId, emitterId);
        });

        // 연결 시간 초과 시
        emitter.onTimeout(() -> {
            sseEmitterRepository.delete(memberId, emitterId);
            emitter.complete();

            log.info("SSE timeout: memberId={}, emitterId={}",
                    memberId, emitterId);
        });
        // 연결 오류 발생 시
        emitter.onError(error -> {
            sseEmitterRepository.delete(memberId, emitterId);

            log.info("SSE error: memberId={}, emitterId={}",
                    memberId, emitterId);
        });

        // SSE 연결 저장
        sseEmitterRepository.save(memberId, emitterId, emitter);

        // 최초 연결 확인 이벤트 전송
        try {
            emitter.send(
                    SseEmitter.event()
                            .name("connect")
                            .data("connected")
            );
        } catch (IOException e) {
            sseEmitterRepository.delete(memberId, emitterId);

            log.debug("SSE 연결 이벤트 실패", e);
        } catch (IllegalStateException e) {
            sseEmitterRepository.delete(memberId, emitterId);
            emitter.completeWithError(e);

            log.debug("SSE 연결 초기화에 실패했습니다.", e);
        }

        return emitter;
    }
}