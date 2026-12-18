package io.github.vectr.community.community.dto.tag;

import io.github.vectr.community.community.entity.tag.Tag;

public record TagSummaryResponseDTO(
        long tagId,
        String tagName
) {
    public static TagSummaryResponseDTO from(Tag tag) {
        return new TagSummaryResponseDTO(
                tag.getId(),
                tag.getName()
        );
    }
}