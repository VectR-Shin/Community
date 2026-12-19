package io.github.vectr.community.community.dto.notice;

import io.github.vectr.community.community.enums.PostKeywordType;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record NoticeSearchRequestDTO(
        @Size(max = 100, message = "{validation.notice.keyword.size}")
        String keyword,

        PostKeywordType keywordType,

        @Positive(message = "{validation.notice.boardId.positive}")
        Long boardId
) {}