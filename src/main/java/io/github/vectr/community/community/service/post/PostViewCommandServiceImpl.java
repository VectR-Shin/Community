package io.github.vectr.community.community.service.post;

import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.community.api.post.PostViewCommandService;
import io.github.vectr.community.community.exception.PostErrorCode;
import io.github.vectr.community.community.repository.jpa.post.PostRepository;
import io.github.vectr.community.community.repository.jpa.post.PostViewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class PostViewCommandServiceImpl implements PostViewCommandService {

    private final PostRepository postRepository;
    private final PostViewRepository postViewRepository;

    @Value("${community.view.deduplication-period}")
    private Duration deduplicationPeriod;

    // 게시글 조회수 집계
    @Override
    @Transactional
    public boolean countView(Long postId, String uuid) {

        // 조회수 집계 여부 확인 및 조회 기록 갱신
        if (!registerView(postId, uuid)) {
            return false;
        }

        // 게시글 조회수 증가
        int updated = postRepository.incrementViewCount(postId);

        if (updated == 0) {
            throw new BusinessException(
                    PostErrorCode.POST_NOT_FOUND
            );
        }

        return true;
    }

    // 조회수 집계 여부 결정 및 집계 기록 갱신
    private boolean registerView(Long postId, String uuid) {
        Instant now = Instant.now();
        Instant threshold = now.minus(deduplicationPeriod);

        // 최초 조회 기록 생성
        int inserted = postViewRepository.insertIfAbsent(
                postId,
                uuid,
                now
        );

        if (inserted == 1) {
            return true;
        }

        // 기존 조회 기록의 집계 유효기간 확인 및 갱신
        int updated = postViewRepository.updateIfExpired(
                postId,
                uuid,
                now,
                threshold
        );

        return updated == 1;
    }
}