package io.github.vectr.community.notification.dto;

import io.github.vectr.community.notification.enums.NotificationActionType;
import io.github.vectr.community.notification.enums.NotificationTargetType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record NotificationCreateRequestDTO(

        @Positive(message = "{validation.notification.boardId.positive}")
        Long boardId,

        @NotNull(message = "{validation.notification.actionType.notNull}")
        NotificationActionType actionType,

        @NotBlank(message = "{validation.notification.content.notBlank}")
        @Size(max = 200, message = "{validation.notification.content.size}")
        String content,

        @NotNull(message = "{validation.notification.targetType.notNull}")
        NotificationTargetType targetType,

        @Positive(message = "{validation.notification.targetId.positive}")
        Long targetId

) {}