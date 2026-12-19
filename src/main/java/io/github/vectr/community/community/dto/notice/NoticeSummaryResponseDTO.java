package io.github.vectr.community.community.dto.notice;

import java.time.Instant;

public record NoticeSummaryResponseDTO(
        long noticeId,
        long boardId,
        String boardName,
        long authorId,
        String authorNickname,
        boolean authorWithdrawn,
        String title,
        long viewCount,
        Instant createdAt
) {
    public static NoticeSummaryResponseDTO from(
            NoticeSummaryProjection projection,
            String authorNickname,
            boolean authorWithdrawn
    ) {
        return new NoticeSummaryResponseDTO(
                projection.noticeId(),
                projection.boardId(),
                projection.boardName(),
                projection.authorId(),
                authorNickname,
                authorWithdrawn,
                projection.title(),
                projection.viewCount(),
                projection.createdAt()
        );
    }
}