package io.github.vectr.community.community.service.popular;

import io.github.vectr.community.community.api.popular.PopularPostCommandService;
import io.github.vectr.community.community.repository.jpa.post.PostRepository;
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
public class PopularPostCommandServiceImpl
        implements PopularPostCommandService {

    private final PostRepository postRepository;

    @Value("${community.post.popular.duration}")
    private Duration duration;

    @Value("${community.post.popular.threshold}")
    private long threshold;

    @Override
    @Transactional
    public void refreshPopularPosts() {
        Instant cutoff = Instant.now().minus(duration);
        long scaledThreshold = threshold * 10;

        int markedCount = postRepository.markPopularPosts(
                cutoff,
                scaledThreshold
        );

        int unmarkedCount = postRepository.unmarkPopularPosts(
                cutoff,
                scaledThreshold
        );

        log.info(
                "인기글 갱신 완료: 선정={}, 해제={}",
                markedCount,
                unmarkedCount
        );
    }
}