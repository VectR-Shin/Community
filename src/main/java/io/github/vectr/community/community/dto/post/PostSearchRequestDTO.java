package io.github.vectr.community.community.dto.post;

import io.github.vectr.community.community.enums.PostKeywordType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PostSearchRequestDTO(
        @Size(max = 100)
        String keyword,

        PostKeywordType keywordType,

        @Positive
        Long boardId,

        @Size(max = 5)
        List<@NotNull @Positive Long> tagIds,

        Boolean isPopular
) {
        public PostSearchRequestDTO {
                tagIds = tagIds == null ? List.of() : tagIds;
        }
}