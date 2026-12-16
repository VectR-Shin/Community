package io.github.vectr.community.community.dto.post.postReaction;

public record PostReactionResult(
        boolean created,
        PostReactionResponseDTO response
) {}