package io.github.vectr.community.member.service.block;

import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.common.util.ConstraintViolationUtils;
import io.github.vectr.community.log.api.LogCommandService;
import io.github.vectr.community.log.enums.LogActionType;
import io.github.vectr.community.log.enums.LogActorRole;
import io.github.vectr.community.log.enums.LogTargetType;
import io.github.vectr.community.member.api.service.block.BlockCommandService;
import io.github.vectr.community.member.dto.block.BlockCreateRequestDTO;
import io.github.vectr.community.member.dto.block.BlockedUserResponseDTO;
import io.github.vectr.community.member.entity.Block;
import io.github.vectr.community.member.entity.Member;
import io.github.vectr.community.member.entity.Profile;
import io.github.vectr.community.member.exception.BlockErrorCode;
import io.github.vectr.community.member.exception.MemberErrorCode;
import io.github.vectr.community.member.exception.ProfileErrorCode;
import io.github.vectr.community.member.repository.BlockRepository;
import io.github.vectr.community.member.repository.MemberRepository;
import io.github.vectr.community.member.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BlockCommandServiceImpl implements BlockCommandService {

    private final BlockRepository blockRepository;
    private final MemberRepository memberRepository;
    private final ProfileRepository profileRepository;

    private final LogCommandService logCommandService;

    @Value("${community.block.max-count}")
    private int maxBlockCount;

    // 사용자 차단
    @Override
    @Transactional
    public BlockedUserResponseDTO createBlock(
            Long memberId,
            BlockCreateRequestDTO blockCreateRequestDTO
    ) {
        Long blockedUserId = blockCreateRequestDTO.blockedUserId();

        // 자기 자신 차단 여부 확인
        if (memberId.equals(blockedUserId)) {
            throw new BusinessException(
                    BlockErrorCode.SELF_BLOCK_NOT_ALLOWED
            );
        }

        // 비관적 쓰기 락 획득 순서 결정
        Long firstMemberId = Math.min(memberId, blockedUserId);
        Long secondMemberId = Math.max(memberId, blockedUserId);

        // 첫 번째 회원 유효성 확인 및 비관적 쓰기 락 획득
        Member firstMember = memberRepository
                .findActiveMemberByIdForUpdate(firstMemberId)
                .orElseThrow(() ->
                        new BusinessException(
                                MemberErrorCode.MEMBER_NOT_FOUND
                        )
                );

        // 두 번째 회원 유효성 확인 및 비관적 쓰기 락 획득
        Member secondMember = memberRepository
                .findActiveMemberByIdForUpdate(secondMemberId)
                .orElseThrow(() ->
                        new BusinessException(
                                MemberErrorCode.MEMBER_NOT_FOUND
                        )
                );

        // 차단자와 차단 대상 구분
        Member blocker = memberId.equals(firstMemberId)
                ? firstMember : secondMember;

        Member blocked = memberId.equals(firstMemberId)
                ? secondMember : firstMember;

        // 차단 관계 중복 여부 확인
        if (blockRepository.existsByBlocker_IdAndBlocked_Id(
                memberId, blockedUserId
        )) {
            throw new BusinessException(
                    BlockErrorCode.BLOCK_ALREADY_EXISTS
            );
        }

        // 최대 차단 가능 인원 확인
        if (blockRepository.countByBlocker_Id(memberId) >= maxBlockCount) {
            throw new BusinessException(
                    BlockErrorCode.BLOCK_LIMIT_EXCEEDED
            );
        }

        // 차단 대상 사용자 프로필 조회
        Profile profile = profileRepository
                .findByMember_Id(blockedUserId)
                .orElseThrow(() ->
                        new BusinessException(
                                ProfileErrorCode.PROFILE_NOT_FOUND
                        )
                );

        // 차단 관계 생성
        Block block = new Block(blocker, blocked);

        // 차단 관계 저장 및 UNIQUE 제약조건 위반 처리
        try {
            block = blockRepository.saveAndFlush(block);
        } catch (DataIntegrityViolationException e) {
            if (ConstraintViolationUtils.isConstraintViolation(
                    e, "uq_block_blocker_blocked"
            )) {
                throw new BusinessException(
                        BlockErrorCode.BLOCK_ALREADY_EXISTS
                );
            }

            throw e;
        }

        // 로그 생성
        logCommandService.createLog(
                memberId,
                LogActorRole.USER,
                null,
                blockedUserId,
                LogTargetType.MEMBER,
                LogActionType.BLOCK,
                "사용자 차단"
        );

        // 응답 DTO 생성
        return new BlockedUserResponseDTO(
                blocked.getId(),
                profile.getNickname(),
                block.getCreatedAt()
        );
    }

    // 사용자 차단 해제
    @Override
    @Transactional
    public void deleteBlock(Long memberId, Long blockedUserId) {

        // 현재 사용자 유효성 확인 및 비관적 쓰기 락 획득
        memberRepository.findActiveMemberByIdForUpdate(memberId)
                .orElseThrow(() ->
                        new BusinessException(
                                MemberErrorCode.MEMBER_NOT_FOUND
                        )
                );

        // 차단 관계 삭제 및 존재 여부 확인
        if (blockRepository.deleteBlock(memberId, blockedUserId) == 0) {
            throw new BusinessException(
                    BlockErrorCode.BLOCK_NOT_FOUND
            );
        }

        // 로그 생성
        logCommandService.createLog(
                memberId,
                LogActorRole.USER,
                null,
                blockedUserId,
                LogTargetType.MEMBER,
                LogActionType.UNBLOCK,
                "사용자 차단 해제"
        );
    }
}