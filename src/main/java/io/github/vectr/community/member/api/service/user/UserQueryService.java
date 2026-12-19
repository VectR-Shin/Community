package io.github.vectr.community.member.api.service.user;

import io.github.vectr.community.member.api.dto.user.AuthorInfoDTO;
import io.github.vectr.community.member.dto.user.UserResponseDTO;
import io.github.vectr.community.member.api.dto.user.UserSummaryResponseDTO;

import java.util.Collection;
import java.util.List;

public interface UserQueryService {
    // 유효한 사용자의 member, profile 정보 단건 조회
    UserResponseDTO getActiveUserInfo(Long memberId);

    // 유효한 사용자 사용자 요약 정보 단건 조회
    UserSummaryResponseDTO getActiveUserSummaryInfo(Long memberId);

    // 리소스 작성자 정보 단건 조회(탈퇴한 사용자도 조회)
    AuthorInfoDTO getAuthorInfo(Long memberId);

    // 리소스 작성자 정보 벌크 조회(탈퇴한 사용자도 조회)
    List<AuthorInfoDTO> getAuthorInfoList(Collection<Long> memberIds);

    // 존재하지 않는 회원, 탈퇴한 회원이라면 오류 반환
    void validateUser(Long memberId);

    // 모든 유효한 사용자(USER)의 Id 조회
    List<Long> findAllActiveUserIds();

    // 닉네임으로 회원 ID 목록 검색
    List<Long> findAllMemberIdsByNickname(String keyword);
}
