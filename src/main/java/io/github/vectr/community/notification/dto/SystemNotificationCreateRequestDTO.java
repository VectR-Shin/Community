package io.github.vectr.community.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SystemNotificationCreateRequestDTO(
        @NotBlank
        @Size(max = 200)
        String content
) {}
