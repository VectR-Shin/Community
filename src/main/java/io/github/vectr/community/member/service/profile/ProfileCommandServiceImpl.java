package io.github.vectr.community.member.service.profile;

import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.common.util.ConstraintViolationUtils;
import io.github.vectr.community.log.api.LogCommandService;
import io.github.vectr.community.log.enums.LogActionType;
import io.github.vectr.community.log.enums.LogActorRole;
import io.github.vectr.community.log.enums.LogTargetType;
import io.github.vectr.community.member.api.service.profile.ProfileCommandService;
import io.github.vectr.community.member.dto.profile.ProfileUpdateRequestDTO;
import io.github.vectr.community.member.dto.profile.ProfileUpdateResponseDTO;
import io.github.vectr.community.member.entity.Profile;
import io.github.vectr.community.member.exception.ProfileErrorCode;
import io.github.vectr.community.member.repository.ProfileRepository;
import org.hibernate.exception.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileCommandServiceImpl implements ProfileCommandService {

    private final ProfileRepository profileRepository;
    private final LogCommandService logCommandService;

    // 유효한 사용자의 프로필 정보 수정
    @Override
    @Transactional
    public ProfileUpdateResponseDTO updateValidProfile(
            Long memberId,
            ProfileUpdateRequestDTO request
    ) {
        // 수정할 필드가 있는지 확인
        if (request.nickname() == null && request.isPublic() == null) {
            throw new BusinessException(
                    ProfileErrorCode.INVALID_PROFILE_UPDATE_REQUEST
            );
        }

        // 현재 사용자의 Profile 조회, 쓰기 락 획득
        Profile profile = profileRepository.findByMemberIdForUpdate(memberId)
                .orElseThrow(() -> new BusinessException(
                        ProfileErrorCode.PROFILE_NOT_FOUND
                ));

        // 실제 변경 여부 확인
        boolean nicknameChanged = request.nickname() != null
                && !request.nickname().equals(profile.getNickname());

        boolean publicChanged = request.isPublic() != null
                && request.isPublic() != profile.isPublicProfile();

        // 닉네임 수정
        if (nicknameChanged) {
            String nickname = request.nickname();

            // 닉네임 중복 확인
            if (profileRepository.existsByNicknameAndMember_IdNot(
                    nickname, memberId
            )) {
                throw new BusinessException(
                        ProfileErrorCode.DUPLICATE_NICKNAME
                );
            }

            profile.updateNickname(nickname);

            try {
                profileRepository.flush();
            } catch (DataIntegrityViolationException e) {
                if (ConstraintViolationUtils.isConstraintViolation(
                        e, "uq_profile_nickname"
                )) {
                    throw new BusinessException(
                            ProfileErrorCode.DUPLICATE_NICKNAME
                    );
                }

                throw e;
            }
        }

        // 프로필 공개 여부 수정
        if (publicChanged) {
            profile.updatePublic(request.isPublic());
        }

        // 실제 변경된 항목이 있는 경우 로그 기록
        if (nicknameChanged || publicChanged) {

            String message = null;

            if (nicknameChanged && publicChanged)
                message = "닉네임 및 프로필 공개 여부 수정";
            else if (nicknameChanged)
                message = "닉네임 수정";
            else
                message = "프로필 공개 여부 수정";

            logCommandService.createLog(
                    memberId,
                    LogActorRole.USER,
                    null,
                    profile.getId(),
                    LogTargetType.PROFILE,
                    LogActionType.UPDATE,
                    message
            );
        }

        // 수정 결과 반환
        return ProfileUpdateResponseDTO.from(profile);
    }
}
