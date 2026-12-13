package io.github.vectr.community.community.scheduler;

import io.github.vectr.community.community.api.popular.PopularCommentCommandService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PopularCommentScheduler {

    private final PopularCommentCommandService popularCommentCommandService;

    @Scheduled(cron = "${community.comment.popular.cron}")
    public void refreshPopularComments() {
        popularCommentCommandService.refreshPopularComments();
    }
}