package io.github.vectr.community.member.service.block;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.member.api.service.block.BlockQueryService;
import io.github.vectr.community.member.dto.block.BlockedUserResponseDTO;
import io.github.vectr.community.member.exception.BlockErrorCode;
import io.github.vectr.community.member.repository.BlockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BlockQueryServiceImpl implements BlockQueryService {

    private final BlockRepository blockRepository;

    // 차단한 사용자인지 확인
    @Override
    @Transactional(readOnly = true)
    public void validateBlockExists(Long blockerId, Long blockedId) {
        if (blockRepository.existsByBlocker_IdAndBlocked_Id(blockerId, blockedId)) {
            throw new BusinessException(BlockErrorCode.BLOCKED_MEMBER);
        }
    }

    // 두 회원 사이의 차단 관계 검증
    @Override
    @Transactional(readOnly = true)
    public void validateBlockBetween(Long memberId, Long targetMemberId) {
        if (blockRepository.existsBlockBetween(memberId, targetMemberId)) {
            throw new BusinessException(BlockErrorCode.BLOCKED_MEMBER);
        }
    }

    // 차단한 사용자인지 여부 반환
    @Override
    @Transactional(readOnly = true)
    public boolean existsBlock(Long blockerId, Long blockedId) {
        return blockRepository.existsByBlocker_IdAndBlocked_Id(
                blockerId,
                blockedId
        );
    }

    // 차단한 사용자 목록 조회
    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<BlockedUserResponseDTO> getBlockedUsers(
            Long memberId,
            int page, int size
    ) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt", "id")
        );

        Page<BlockedUserResponseDTO> blockedUsers =
                blockRepository.findBlockedUsers(memberId, pageable);

        return PageResponseDTO.from(blockedUsers);
    }

    // 현재 사용자가 차단한 회원 ID 목록 조회
    @Override
    @Transactional(readOnly = true)
    public List<Long> findBlockedMemberIds(Long memberId) {
        return blockRepository.findBlockedMemberIds(memberId);
    }
}
