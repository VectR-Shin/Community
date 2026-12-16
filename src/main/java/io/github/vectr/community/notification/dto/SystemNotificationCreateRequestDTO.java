package io.github.vectr.community.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SystemNotificationCreateRequestDTO(

        @NotBlank(message = "{validation.systemNotification.content.notBlank}")
        @Size(max = 200, message = "{validation.systemNotification.content.size}")
        String content

) {}
