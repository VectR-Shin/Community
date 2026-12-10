package io.github.vectr.community.member.dto.profile;

import io.github.vectr.community.member.entity.Profile;

import java.time.Instant;

public record ProfileResponseDTO(
        Long memberId,
        String nickname,
        boolean isPublic,
        Instant createdAt
) {
    public static ProfileResponseDTO from(Profile profile) {
        boolean isPublic = profile.isPublicProfile();

        return new ProfileResponseDTO(
                isPublic ? profile.getMember().getId() : null,
                profile.getNickname(),
                isPublic,
                isPublic ? profile.getCreatedAt() : null
        );
    }
}
