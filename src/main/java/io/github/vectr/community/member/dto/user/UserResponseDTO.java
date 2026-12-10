package io.github.vectr.community.member.dto.user;

import io.github.vectr.community.member.entity.Member;
import io.github.vectr.community.member.entity.Profile;
import io.github.vectr.community.member.enums.MemberRole;

import java.time.Instant;

public record UserResponseDTO(
        long memberId,
        MemberRole role,
        String nickname,
        String email,
        boolean isPublic,
        Instant createdAt
) {
    public static UserResponseDTO from(Member member, Profile profile) {
        return new UserResponseDTO(
                member.getId(),
                member.getRole(),
                profile.getNickname(),
                member.getEmail(),
                profile.isPublicProfile(),
                member.getCreatedAt()
        );
    }
}
