package io.github.vectr.community.member.api.service.block;

import io.github.vectr.community.member.dto.block.BlockCreateRequestDTO;
import io.github.vectr.community.member.dto.block.BlockedUserResponseDTO;

public interface BlockCommandService {
    // 사용자 차단
    BlockedUserResponseDTO createBlock(Long memberId, BlockCreateRequestDTO blockCreateRequestDTO);

    // 사용자 차단 해제
    void deleteBlock(Long memberId, Long blockedUserId);
}
