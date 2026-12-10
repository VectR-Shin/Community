package io.github.vectr.community.community.dto.tag;

import io.github.vectr.community.community.entity.tag.Tag;

import java.time.Instant;

public record TagResponseDTO(
        long tagId,
        long boardId,
        String tagName,
        Instant createdAt
) {
    public static TagResponseDTO from(Tag tag) {
        return new TagResponseDTO(
                tag.getId(),
                tag.getBoard().getId(),
                tag.getName(),
                tag.getCreatedAt()
        );
    }
}