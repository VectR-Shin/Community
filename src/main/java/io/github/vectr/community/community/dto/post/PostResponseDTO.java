package io.github.vectr.community.community.dto.post;

import io.github.vectr.community.community.dto.tag.PostTagResponseDTO;
import io.github.vectr.community.community.entity.post.Post;
import io.github.vectr.community.community.enums.ReactionType;

import java.time.Instant;
import java.util.List;

public record PostResponseDTO(
        long postId,
        long boardId,
        String boardName,
        long authorId,
        String authorNickname,
        boolean authorWithdrawn,
        String title,
        String content,
        long viewCount,
        long commentCount,
        long likeCount,
        long dislikeCount,
        boolean isPopular,
        ReactionType myReaction,
        List<PostTagResponseDTO> tags,
        Instant createdAt,
        Instant updatedAt
) {
    public static PostResponseDTO from(
            Post post,
            String authorNickname,
            boolean authorWithdrawn,
            ReactionType myReaction,
            List<PostTagResponseDTO> tags
    ) {
        return new PostResponseDTO(
                post.getId(),
                post.getBoard().getId(),
                post.getBoard().getName(),
                post.getMemberId(),
                authorNickname,
                authorWithdrawn,
                post.getTitle(),
                post.getContent(),
                post.getViewCount(),
                post.getCommentCount(),
                post.getLikeCount(),
                post.getDislikeCount(),
                post.isPopular(),
                myReaction,
                tags,
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }
}
