package io.github.vectr.community.community.repository.jpa.tag;

import io.github.vectr.community.community.dto.tag.PostTagResponseDTO;
import io.github.vectr.community.community.entity.tag.PostTag;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PostTagRepository extends JpaRepository<PostTag, Long> {

    // 게시글에 적용된 태그 및 투표 정보 조회
    @Query("""
        SELECT new io.github.vectr.community.community.dto.tag.PostTagResponseDTO(
            t.id,
            t.name,
            pt.relevantCount,
            pt.irrelevantCount,
            myVote.tagVoteType
        )
        FROM PostTag pt
        JOIN pt.tag t
        LEFT JOIN PostTagVote myVote
            ON myVote.postTag = pt
            AND myVote.memberId = :memberId
        WHERE pt.post.id = :postId
          AND pt.deletedAt IS NULL
        ORDER BY pt.id ASC
        """)
    List<PostTagResponseDTO> findPostTagResponses(
            @Param("postId") Long postId,
            @Param("memberId") Long memberId
    );

    // 적용 해제된 관계를 포함한 전체 게시글 태그 관계 조회
    // 비관적 쓰기 락 획득
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT pt
    FROM PostTag pt
    WHERE pt.post.id = :postId
    ORDER BY pt.id ASC
    """)
    List<PostTag> findAllByPostIdForUpdate(
            @Param("postId") Long postId
    );

    // 적용된 게시글 태그 관계 조회 및 비관적 쓰기 락 획득
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT pt
    FROM PostTag pt
    WHERE pt.post.id = :postId
      AND pt.tag.id = :tagId
      AND pt.deletedAt IS NULL
    """)
    Optional<PostTag> findByPostIdAndTagIdForUpdate(
            Long postId,
            Long tagId
    );
}
