package io.github.vectr.community.member.api.dto.user;

public record AuthorInfoDTO(
        Long memberId,
        String nickname,
        boolean withdrawn
) {}
