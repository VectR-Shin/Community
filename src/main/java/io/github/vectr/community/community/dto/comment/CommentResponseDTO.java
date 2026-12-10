package io.github.vectr.community.community.dto.comment;

import io.github.vectr.community.community.entity.comment.Comment;
import io.github.vectr.community.community.enums.ReactionType;

import java.time.Instant;

public record CommentResponseDTO(
        long commentId,
        Long parentId,
        long authorId,
        String authorNickname,
        boolean authorWithdrawn,
        boolean authorBlocked,
        long postId,
        String content,
        Long likeCount,
        Long dislikeCount,
        long replyCount,
        ReactionType myReaction,
        Instant createdAt,
        Instant updatedAt,
        Instant deletedAt
) {
    public static CommentResponseDTO from(
            Comment comment,
            String authorNickname,
            boolean authorWithdrawn,
            boolean authorBlocked,
            ReactionType myReaction
    ) {
        return new CommentResponseDTO(
                comment.getId(),
                comment.getParent() == null
                        ? null
                        : comment.getParent().getId(),
                comment.getMemberId(),
                authorNickname,
                authorWithdrawn,
                authorBlocked,
                comment.getPost().getId(),
                comment.getContent(),
                comment.getLikeCount(),
                comment.getDislikeCount(),
                comment.getReplyCount(),
                myReaction,
                comment.getCreatedAt(),
                comment.getUpdatedAt(),
                comment.getDeletedAt()
        );
    }
}