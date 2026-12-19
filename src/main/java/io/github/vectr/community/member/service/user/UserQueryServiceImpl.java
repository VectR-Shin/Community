package io.github.vectr.community.member.service.user;

import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.member.api.service.user.UserQueryService;
import io.github.vectr.community.member.api.dto.user.AuthorInfoDTO;
import io.github.vectr.community.member.dto.user.UserResponseDTO;
import io.github.vectr.community.member.api.dto.user.UserSummaryResponseDTO;
import io.github.vectr.community.member.entity.Member;
import io.github.vectr.community.member.entity.Profile;
import io.github.vectr.community.member.enums.MemberRole;
import io.github.vectr.community.member.exception.MemberErrorCode;
import io.github.vectr.community.member.exception.ProfileErrorCode;
import io.github.vectr.community.member.repository.MemberRepository;
import io.github.vectr.community.member.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserQueryServiceImpl implements UserQueryService {

    private final MemberRepository memberRepository;
    private final ProfileRepository profileRepository;

    // 유효한 사용자의 member, profile 정보 단건 조회
    @Override
    public UserResponseDTO getActiveUserInfo(Long memberId) {
        Member member = memberRepository.findByIdAndDeletedAtIsNull(memberId)
                .orElseThrow(() ->
                        new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND)
                );

        Profile profile = profileRepository.findByMember_Id(memberId)
                .orElseThrow(() ->
                        new BusinessException(ProfileErrorCode.PROFILE_NOT_FOUND)
                );

        return UserResponseDTO.from(member, profile);
    }

    // 유효한 사용자 요약 정보 단건 조회
    @Override
    public UserSummaryResponseDTO getActiveUserSummaryInfo(Long memberId) {
        Member member = memberRepository.findByIdAndDeletedAtIsNull(memberId)
                .orElseThrow(() ->
                        new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND)
                );

        Profile profile = profileRepository.findByMember_Id(memberId)
                .orElseThrow(() ->
                        new BusinessException(ProfileErrorCode.PROFILE_NOT_FOUND)
                );

        return UserSummaryResponseDTO.from(member, profile);
    }

    // 리소스 작성자 정보 단건 조회(탈퇴한 사용자도 조회)
    @Override
    public AuthorInfoDTO getAuthorInfo(Long memberId) {
        return memberRepository.findAuthorInfoById(memberId)
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));
    }

    // 리소스 작성자 정보 벌크 조회(탈퇴한 사용자도 조회)
    @Override
    public List<AuthorInfoDTO> getAuthorInfoList(Collection<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return List.of();
        }

        // 중복 ID 제거
        Set<Long> distinctMemberIds = new HashSet<>(memberIds);

        // IN 조건 사용
        return memberRepository.findAuthorInfosByIds(distinctMemberIds);
    }

    // 존재하지 않는 회원, 탈퇴한 회원이라면 오류 반환
    public void validateUser(Long memberId) {
        if (!memberRepository.existsByIdAndDeletedAtIsNull(memberId)) {
            throw new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND);
        }
    }

    // 모든 유효한 사용자(USER)의 ID 조회
    @Override
    public List<Long> findAllActiveUserIds() {
        return memberRepository.findAllActiveMemberIdsByRole(MemberRole.USER);
    }

    // 닉네임 부분 일치 검색을 통한 회원 ID 목록 조회
    @Override
    public List<Long> findAllMemberIdsByNickname(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }

        String escapedKeyword = keyword
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");

        return profileRepository.findAllMemberIdsByNickname(
                escapedKeyword
        );
    }
}
