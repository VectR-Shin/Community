package io.github.vectr.community.member.dto.block;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BlockCreateRequestDTO(
        @NotNull
        @Positive
        Long blockedUserId
) {}