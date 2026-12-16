package io.github.vectr.community.community.dto.post;

import io.github.vectr.community.community.enums.PostKeywordType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PostSearchRequestDTO(

        @Size(max = 100, message = "{validation.post.keyword.size}")
        String keyword,

        PostKeywordType keywordType,

        @Positive(message = "{validation.post.boardId.positive}")
        Long boardId,

        @Size(max = 5, message = "{validation.post.tagIds.size}")
        List<
                @NotNull(message = "{validation.post.tagId.notNull}")
                @Positive(message = "{validation.post.tagId.positive}")
                        Long
                > tagIds,

        Boolean isPopular

) {
        public PostSearchRequestDTO {
                tagIds = tagIds == null ? List.of() : tagIds;
        }
}