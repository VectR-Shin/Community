package io.github.vectr.community.community.dto.post.postReaction;

import io.github.vectr.community.community.entity.post.Post;
import io.github.vectr.community.community.enums.ReactionType;

public record PostReactionResponseDTO(
        ReactionType myReaction,
        long likeCount,
        long dislikeCount
) {
    public static PostReactionResponseDTO from(
            Post post,
            ReactionType myReaction
    ) {
        return new PostReactionResponseDTO(
                myReaction,
                post.getLikeCount(),
                post.getDislikeCount()
        );
    }
}