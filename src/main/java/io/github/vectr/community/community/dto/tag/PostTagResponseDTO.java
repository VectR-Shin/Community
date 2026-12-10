package io.github.vectr.community.community.dto.tag;

import io.github.vectr.community.community.entity.tag.Tag;
import io.github.vectr.community.community.enums.TagVoteType;

public record PostTagResponseDTO(
        long tagId,
        String tagName,
        long relevantCount,
        long irrelevantCount,
        TagVoteType myVote
) {
    public static PostTagResponseDTO from(
            Tag tag,
            long relevantCount,
            long irrelevantCount,
            TagVoteType myVote
    ) {
        return new PostTagResponseDTO(
                tag.getId(),
                tag.getName(),
                relevantCount,
                irrelevantCount,
                myVote
        );
    }
}
