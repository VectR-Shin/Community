package io.github.vectr.community.community.dto.post.postReaction;

import io.github.vectr.community.community.enums.ReactionType;
import jakarta.validation.constraints.NotNull;

public record PostReactionRequestDTO(

        @NotNull(message = "{validation.postReaction.reactionType.notNull}")
        ReactionType reactionType

) {}