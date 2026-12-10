package io.github.vectr.community.member.api.service.user;

import io.github.vectr.community.member.enums.MemberProvider;

public interface UserCommandService {

    // 현재 사용자 탈퇴 처리
    void withdrawValidUser(Long memberId, MemberProvider provider, String providerSub);
}
