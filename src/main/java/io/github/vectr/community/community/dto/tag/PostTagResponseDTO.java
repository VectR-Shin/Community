package io.github.vectr.community.community.dto.tag;

import io.github.vectr.community.community.entity.tag.PostTag;
import io.github.vectr.community.community.enums.TagVoteType;

public record PostTagResponseDTO(
        long tagId,
        String tagName,
        long relevantCount,
        long irrelevantCount,
        TagVoteType myVote
) {

    public static PostTagResponseDTO from(
            PostTag postTag,
            TagVoteType myVote
    ) {
        return new PostTagResponseDTO(
                postTag.getTag().getId(),
                postTag.getTag().getName(),
                postTag.getRelevantCount(),
                postTag.getIrrelevantCount(),
                myVote
        );
    }
}
