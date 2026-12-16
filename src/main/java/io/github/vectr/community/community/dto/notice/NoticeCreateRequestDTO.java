package io.github.vectr.community.community.dto.notice;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NoticeCreateRequestDTO(

        @NotBlank(message = "{validation.notice.title.notBlank}")
        @Size(max = 50, message = "{validation.notice.title.size}")
        String title,

        @NotBlank(message = "{validation.notice.content.notBlank}")
        @Size(max = 5000, message = "{validation.notice.content.size}")
        String content

) {}
