package io.github.vectr.community.community.scheduler;

import io.github.vectr.community.community.api.popular.PopularPostCommandService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PopularPostScheduler {

    private final PopularPostCommandService popularPostCommandService;

    @Scheduled(cron = "${community.post.popular.cron}")
    public void refreshPopularPosts() {
        popularPostCommandService.refreshPopularPosts();
    }
}