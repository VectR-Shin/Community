package io.github.vectr.community.member.dto.block;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BlockCreateRequestDTO(

        @NotNull(message = "{validation.block.blockedUserId.notNull}")
        @Positive(message = "{validation.block.blockedUserId.positive}")
        Long blockedUserId

) {}