package io.github.vectr.community.member.api.service.block;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.member.dto.block.BlockedUserResponseDTO;

public interface BlockQueryService {

    // 차단한 사용자인지 확인
    void validateBlockExists(Long blockerId, Long blockedId);

    // 차단한 사용자인지 여부 반환
    boolean existsBlock(Long blockerId, Long blockedId);

    // 차단한 사용자 목록 조회
    PageResponseDTO<BlockedUserResponseDTO> getBlockedUsers(
            Long memberId,
            int page, int size
    );
}
