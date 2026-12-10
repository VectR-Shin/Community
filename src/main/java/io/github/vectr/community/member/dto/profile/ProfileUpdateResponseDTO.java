package io.github.vectr.community.member.dto.profile;

import io.github.vectr.community.member.entity.Profile;

public record ProfileUpdateResponseDTO(
        String nickname,
        boolean isPublic
) {
    public static ProfileUpdateResponseDTO from(Profile profile) {
        return new ProfileUpdateResponseDTO(
                profile.getNickname(),
                profile.isPublicProfile()
        );
    }
}