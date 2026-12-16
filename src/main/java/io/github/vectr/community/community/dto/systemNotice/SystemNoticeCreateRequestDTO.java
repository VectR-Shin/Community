package io.github.vectr.community.community.dto.systemNotice;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SystemNoticeCreateRequestDTO(

        @NotBlank(message = "{validation.systemNotice.title.notBlank}")
        @Size(max = 50, message = "{validation.systemNotice.title.size}")
        String title,

        @NotBlank(message = "{validation.systemNotice.content.notBlank}")
        @Size(max = 5000, message = "{validation.systemNotice.content.size}")
        String content

) {}
