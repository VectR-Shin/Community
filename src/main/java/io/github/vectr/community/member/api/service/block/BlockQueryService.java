package io.github.vectr.community.member.api.service.block;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.member.dto.block.BlockedUserResponseDTO;

import java.util.List;

public interface BlockQueryService {

    // 차단한 사용자인지 확인
    void validateBlockExists(Long blockerId, Long blockedId);

    // 두 회원 사이의 차단 관계 검증
    void validateBlockBetween(Long memberId, Long targetMemberId);

    // 차단한 사용자인지 여부 반환
    boolean existsBlock(Long blockerId, Long blockedId);

    // 차단한 사용자 목록 조회
    PageResponseDTO<BlockedUserResponseDTO> getBlockedUsers(
            Long memberId,
            int page, int size
    );

    // 현재 사용자가 차단한 회원 ID 목록 조회
    List<Long> findBlockedMemberIds(Long memberId);
}
