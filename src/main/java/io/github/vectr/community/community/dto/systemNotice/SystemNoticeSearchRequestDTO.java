package io.github.vectr.community.community.dto.systemNotice;

import io.github.vectr.community.community.enums.SystemNoticeKeywordType;
import jakarta.validation.constraints.Size;

public record SystemNoticeSearchRequestDTO(
        @Size(max = 100)
        String keyword,

        SystemNoticeKeywordType keywordType
) {}