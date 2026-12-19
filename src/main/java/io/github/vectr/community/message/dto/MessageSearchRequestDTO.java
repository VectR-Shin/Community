package io.github.vectr.community.message.dto;

import io.github.vectr.community.message.enums.MessageType;
import jakarta.validation.constraints.Size;

public record MessageSearchRequestDTO(
        MessageType messageType,

        Boolean isRead,

        @Size(
                max = 20,
                message = "{validation.message.nickname.size}"
        )
        String nickname
) {}