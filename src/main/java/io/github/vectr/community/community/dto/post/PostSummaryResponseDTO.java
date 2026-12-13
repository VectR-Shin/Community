package io.github.vectr.community.community.dto.post;

import io.github.vectr.community.community.entity.post.Post;

import java.time.Instant;

public record PostSummaryResponseDTO(
        long postId,
        long boardId,
        String boardName,
        long authorId,
        String authorNickname,
        boolean authorWithdrawn,
        String title,
        long viewCount,
        long commentCount,
        long likeCount,
        long dislikeCount,
        boolean isPopular,
        Instant createdAt
) {
    public static PostSummaryResponseDTO from(
            Post post,
            String authorNickname,
            boolean authorWithdrawn
    ) {
        return new PostSummaryResponseDTO(
                post.getId(),
                post.getBoard().getId(),
                post.getBoard().getName(),
                post.getMemberId(),
                authorNickname,
                authorWithdrawn,
                post.getTitle(),
                post.getViewCount(),
                post.getCommentCount(),
                post.getLikeCount(),
                post.getDislikeCount(),
                post.isPopular(),
                post.getCreatedAt()
        );
    }

    public static PostSummaryResponseDTO from(
            PostSummaryProjection post,
            String authorNickname,
            boolean authorWithdrawn
    ) {
        return new PostSummaryResponseDTO(
                post.postId(),
                post.boardId(),
                post.boardName(),
                post.authorId(),
                authorNickname,
                authorWithdrawn,
                post.title(),
                post.viewCount(),
                post.commentCount(),
                post.likeCount(),
                post.dislikeCount(),
                post.isPopular(),
                post.createdAt()
        );
    }
}