package io.github.vectr.community.community.dto.tag.TagVote;

import io.github.vectr.community.community.dto.tag.PostTagResponseDTO;

public record TagVoteResult(
        boolean created,
        PostTagResponseDTO response
) {}