package io.github.vectr.community.community.service.popular;

import io.github.vectr.community.community.api.popular.PopularCommentCommandService;
import io.github.vectr.community.community.repository.jpa.comment.CommentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class PopularCommentCommandServiceImpl implements PopularCommentCommandService {

    private final CommentRepository commentRepository;

    @Value("${community.comment.popular.duration}")
    private Duration duration;

    @Value("${community.comment.popular.threshold}")
    private long threshold;

    @Override
    @Transactional
    public void refreshPopularComments() {
        Instant cutoff = Instant.now().minus(duration);

        int markedCount = commentRepository.markPopularComments(
                cutoff,
                threshold
        );

        int unmarkedCount = commentRepository.unmarkPopularComments(
                cutoff,
                threshold
        );

        log.info(
                "인기 댓글 갱신: 선정={}, 해제={}",
                markedCount,
                unmarkedCount
        );
    }
}