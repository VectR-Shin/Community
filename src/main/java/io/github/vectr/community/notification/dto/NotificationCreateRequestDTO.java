package io.github.vectr.community.notification.dto;

import io.github.vectr.community.notification.enums.NotificationActionType;
import io.github.vectr.community.notification.enums.NotificationTargetType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record NotificationCreateRequestDTO(
        @Positive
        Long boardId,

        @NotNull
        NotificationActionType actionType,

        @NotBlank
        @Size(max = 200)
        String content,

        @NotNull
        NotificationTargetType targetType,

        @Positive
        Long targetId
) {}