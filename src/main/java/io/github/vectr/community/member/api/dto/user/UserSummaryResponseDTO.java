package io.github.vectr.community.member.api.dto.user;

import io.github.vectr.community.member.entity.Member;
import io.github.vectr.community.member.entity.Profile;

import java.time.Instant;

public record UserSummaryResponseDTO(
        long memberId,
        String nickname,
        Instant createdAt
) {
    public static UserSummaryResponseDTO from(Member member, Profile profile) {
        return new UserSummaryResponseDTO(
                member.getId(),
                profile.getNickname(),
                member.getCreatedAt()
        );
    }
}