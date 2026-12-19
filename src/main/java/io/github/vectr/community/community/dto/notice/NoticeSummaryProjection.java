package io.github.vectr.community.community.dto.notice;

import java.time.Instant;

public record NoticeSummaryProjection(
        long noticeId,
        long boardId,
        String boardName,
        long authorId,
        String title,
        long viewCount,
        Instant createdAt
) {}