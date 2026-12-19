package io.github.vectr.community.member.repository;

import io.github.vectr.community.member.dto.block.BlockedUserResponseDTO;
import io.github.vectr.community.member.entity.Block;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BlockRepository extends JpaRepository<Block, Long> {
    // 특정 사용자가 차단하거나 차단당한 모든 관계 삭제
    @Modifying
    @Query("""
    DELETE FROM Block b
    WHERE b.blocker.id = :memberId
       OR b.blocked.id = :memberId
    """)
    int deleteAllByMemberId(
            @Param("memberId") Long memberId
    );

    // blockId, blockedId 에 해당하는 차단 관계가 있는지 조회
    boolean existsByBlocker_IdAndBlocked_Id(Long blockerId, Long blockedId);

    // 두 회원 사이의 양방향 차단 관계 존재 여부 확인
    @Query("""
    SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END
    FROM Block b
    WHERE (b.blocker.id = :memberId
        AND b.blocked.id = :targetMemberId)
       OR (b.blocker.id = :targetMemberId
        AND b.blocked.id = :memberId)
    """)
    boolean existsBlockBetween(
            Long memberId,
            Long targetMemberId
    );

    // 특정 사용자가 생성한 차단 관계 개수 조회
    long countByBlocker_Id(Long blockerId);

    // 차단한 사용자 목록 조회
    @Query("""
    SELECT new io.github.vectr.community.member.dto.block.BlockedUserResponseDTO(
        b.blocked.id,
        p.nickname,
        b.createdAt
    )
    FROM Block b
    JOIN Profile p ON p.member.id = b.blocked.id
    WHERE b.blocker.id = :memberId
    """)
    Page<BlockedUserResponseDTO> findBlockedUsers(
            @Param("memberId") Long memberId,
            Pageable pageable
    );

    // 사용자가 차단한 회원 ID 목록 조회
    @Query("""
    SELECT b.blocked.id
    FROM Block b
    WHERE b.blocker.id = :memberId
    """)
    List<Long> findBlockedMemberIds(
            @Param("memberId") Long memberId
    );

    // 사용자 차단 관계 삭제
    @Modifying
    @Query("""
    DELETE FROM Block b
    WHERE b.blocker.id = :blockerId
      AND b.blocked.id = :blockedId
    """)
    int deleteBlock(
            @Param("blockerId") Long blockerId,
            @Param("blockedId") Long blockedId
    );
}
