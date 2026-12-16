package io.github.vectr.community.notification.dto;

import io.github.vectr.community.notification.enums.SystemNotificationKeywordType;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record SystemNotificationSearchRequestDTO(

        Instant startAt,

        Instant endAt,

        SystemNotificationKeywordType keywordType,

        @Size(max = 100, message = "{validation.systemNotification.keyword.size}")
        String keyword

) {}