package io.github.vectr.community.member.dto.block;

import java.time.Instant;

public record BlockedUserResponseDTO(
        long blockedUserId,
        String blockedUserNickname,
        Instant createdAt
) {}