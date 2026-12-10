package io.github.vectr.community.notification.repository;

import org.springframework.stereotype.Repository;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class SseEmitterRepository {

    private final Map<Long, Map<String, SseEmitter>> emitters =
            new ConcurrentHashMap<>();

    // SSE 연결 저장
    public void save(
            Long memberId,
            String emitterId,
            SseEmitter emitter
    ) {
        emitters.compute(memberId, (key, memberEmitters) -> {
            if (memberEmitters == null) {
                memberEmitters = new ConcurrentHashMap<>();
            }

            memberEmitters.put(emitterId, emitter);

            return memberEmitters;
        });
    }

    // 특정 회원의 모든 SSE 연결 조회
    public Map<String, SseEmitter> findAllByMemberId(Long memberId) {
        Map<String, SseEmitter> memberEmitters =
                emitters.get(memberId);

        return memberEmitters == null
                ? Map.of()
                : Map.copyOf(memberEmitters);
    }

    // 특정 SSE 연결 제거
    public void delete(Long memberId, String emitterId) {
        emitters.computeIfPresent(memberId, (key, memberEmitters) -> {
            memberEmitters.remove(emitterId);

            return memberEmitters.isEmpty()
                    ? null
                    : memberEmitters;
        });
    }

    // 전체 SSE 연결 조회
    public Map<Long, Map<String, SseEmitter>> findAll() {
        Map<Long, Map<String, SseEmitter>> result =
                new ConcurrentHashMap<>();

        emitters.forEach((memberId, memberEmitters) ->
                result.put(memberId, Map.copyOf(memberEmitters))
        );

        return Map.copyOf(result);
    }
}