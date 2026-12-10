package io.github.vectr.community.community.dto.notice;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NoticeCreateRequestDTO(
        @Size(max = 50)
        @NotBlank
        String title,

        @Size(max = 5000)
        @NotBlank
        String content
) {}
