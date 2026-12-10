package io.github.vectr.community.member.api.service.profile;

import io.github.vectr.community.member.dto.profile.ProfileResponseDTO;
import org.springframework.transaction.annotation.Transactional;

public interface ProfileQueryService {

    // 프로필 공개 설정한 유효 사용자의 프로필 조회
    ProfileResponseDTO getValidProfile(Long memberId);

    // 공개 프로필 조회 가능 여부 확인
    void validateProfileExistsAndIsPublic(Long memberId);
}
