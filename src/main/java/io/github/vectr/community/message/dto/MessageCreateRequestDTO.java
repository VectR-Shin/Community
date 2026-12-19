package io.github.vectr.community.message.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MessageCreateRequestDTO(
        @NotNull(message = "{validation.message.receiverId.notNull}")
        @Positive(message = "{validation.message.receiverId.positive}")
        Long receiverId,

        @NotBlank(message = "{validation.message.content.notBlank}")
        @Size(max = 500, message = "{validation.message.content.size}")
        String content
) {}