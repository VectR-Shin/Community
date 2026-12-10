package io.github.vectr.community.community.dto.category;

import io.github.vectr.community.community.entity.board.BoardCategory;

import java.time.Instant;

public record CategoryResponseDTO(
        long categoryId,
        String categoryName,
        Instant createdAt
) {
    public static CategoryResponseDTO from(BoardCategory category) {
        return new CategoryResponseDTO(
                category.getId(),
                category.getName(),
                category.getCreatedAt()
        );
    }
}