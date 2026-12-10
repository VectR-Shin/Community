package io.github.vectr.community.member.service.profile;

import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.common.exception.CommonErrorCode;
import io.github.vectr.community.member.api.service.profile.ProfileQueryService;
import io.github.vectr.community.member.dto.profile.ProfileResponseDTO;
import io.github.vectr.community.member.entity.Profile;
import io.github.vectr.community.member.exception.MemberErrorCode;
import io.github.vectr.community.member.exception.ProfileErrorCode;
import io.github.vectr.community.member.repository.MemberRepository;
import io.github.vectr.community.member.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileQueryServiceImpl implements ProfileQueryService {

    private final MemberRepository memberRepository;
    private final ProfileRepository profileRepository;

    // 유효한 사용자의 프로필 조회
    @Override
    @Transactional(readOnly = true)
    public ProfileResponseDTO getValidProfile(Long memberId) {
        // 1. 사용자 유효성 검증
        if (!memberRepository.existsByIdAndDeletedAtIsNull(memberId)) {
            throw new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND);
        }

        // 2. 프로필 정보 조회
        Profile profile = profileRepository.findByMember_Id(memberId)
                .orElseThrow(() ->
                        new BusinessException(ProfileErrorCode.PROFILE_NOT_FOUND)
                );

        // 3. DTO 변환 및 반환
        return ProfileResponseDTO.from(profile);
    }

    // 공개 프로필 조회 가능 여부 및 프로필 유효성 확인
    @Override
    @Transactional(readOnly = true)
    public void validateProfileExistsAndIsPublic(Long memberId) {
        boolean isPublic = profileRepository
                .findPublicProfileByMemberId(memberId)
                .orElseThrow(() ->
                        new BusinessException(ProfileErrorCode.PROFILE_NOT_FOUND)
                );

        if (!isPublic) {
            throw new BusinessException(ProfileErrorCode.PRIVATE_PROFILE);
        }
    }
}
