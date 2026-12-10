package io.github.vectr.community.community.dto.notice;

import io.github.vectr.community.community.entity.post.Post;

import java.time.Instant;

public record NoticeResponseDTO(
        long noticeId,
        long boardId,
        String boardName,
        long authorId,
        String authorNickname,
        boolean authorWithdrawn,
        String title,
        String content,
        long viewCount,
        Instant createdAt,
        Instant updatedAt
) {
    public static NoticeResponseDTO from(
            Post notice,
            String authorNickname,
            boolean authorWithdrawn
    ) {
        return new NoticeResponseDTO(
                notice.getId(),
                notice.getBoard().getId(),
                notice.getBoard().getName(),
                notice.getMemberId(),
                authorNickname,
                authorWithdrawn,
                notice.getTitle(),
                notice.getContent(),
                notice.getViewCount(),
                notice.getCreatedAt(),
                notice.getUpdatedAt()
        );
    }
}
