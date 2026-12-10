package io.github.vectr.community.community.dto.systemNotice;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SystemNoticeCreateRequestDTO(
        @Size(max = 50)
        @NotBlank
        String title,

        @Size(max = 5000)
        @NotBlank
        String content
) {}
