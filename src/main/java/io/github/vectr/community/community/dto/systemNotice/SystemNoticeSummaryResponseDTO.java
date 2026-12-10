package io.github.vectr.community.community.dto.systemNotice;

import io.github.vectr.community.community.entity.systemNotice.SystemNotice;

import java.time.Instant;

public record SystemNoticeSummaryResponseDTO(
        long systemNoticeId,
        long authorId,
        String authorNickname,
        boolean authorWithdrawn,
        String title,
        long viewCount,
        Instant createdAt
) {
    public static SystemNoticeSummaryResponseDTO from(
            SystemNotice systemNotice,
            String authorNickname,
            boolean authorWithdrawn
    ) {
        return new SystemNoticeSummaryResponseDTO(
                systemNotice.getId(),
                systemNotice.getMemberId(),
                authorNickname,
                authorWithdrawn,
                systemNotice.getTitle(),
                systemNotice.getViewCount(),
                systemNotice.getCreatedAt()
        );
    }
}