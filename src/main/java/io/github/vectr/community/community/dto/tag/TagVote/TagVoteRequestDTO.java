package io.github.vectr.community.community.dto.tag.TagVote;

import io.github.vectr.community.community.enums.TagVoteType;
import jakarta.validation.constraints.NotNull;

public record TagVoteRequestDTO(
        @NotNull(
                message = "{validation.tagVote.voteType.notNull}"
        )
        TagVoteType voteType
) {}