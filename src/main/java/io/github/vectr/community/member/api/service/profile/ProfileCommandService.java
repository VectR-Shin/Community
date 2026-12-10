package io.github.vectr.community.member.api.service.profile;

import io.github.vectr.community.member.dto.profile.ProfileUpdateRequestDTO;
import io.github.vectr.community.member.dto.profile.ProfileUpdateResponseDTO;
import org.springframework.transaction.annotation.Transactional;

public interface ProfileCommandService {

    // 유효한 사용자의 프로필 정보 수정
    ProfileUpdateResponseDTO updateValidProfile(Long memberId, ProfileUpdateRequestDTO request);
}
