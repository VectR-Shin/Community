package io.github.vectr.community.community.dto.systemNotice;

import io.github.vectr.community.community.entity.systemNotice.SystemNotice;

import java.time.Instant;

public record SystemNoticeResponseDTO(
        long systemNoticeId,
        long authorId,
        String authorNickname,
        boolean authorWithdrawn,
        String title,
        String content,
        long viewCount,
        Instant createdAt,
        Instant updatedAt
) {
    public static SystemNoticeResponseDTO from(
            SystemNotice systemNotice,
            String authorNickname,
            boolean authorWithdrawn
    ) {
        return new SystemNoticeResponseDTO(
                systemNotice.getId(),
                systemNotice.getMemberId(),
                authorNickname,
                authorWithdrawn,
                systemNotice.getTitle(),
                systemNotice.getContent(),
                systemNotice.getViewCount(),
                systemNotice.getCreatedAt(),
                systemNotice.getUpdatedAt()
        );
    }
}