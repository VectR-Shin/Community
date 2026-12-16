package io.github.vectr.community.community.repository.jpa.post;

import io.github.vectr.community.community.entity.post.PostReaction;
import io.github.vectr.community.community.enums.ReactionType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PostReactionRepository extends JpaRepository<PostReaction, Long> {

    // 특정 사용자의 게시글 추천 및 비추천 여부 조회
    @Query("""
        SELECT pr.reactionType
        FROM PostReaction pr
        WHERE pr.memberId = :memberId
          AND pr.post.id = :postId
        """)
    Optional<ReactionType> findReactionType(
            @Param("memberId") Long memberId,
            @Param("postId") Long postId
    );

    // 특정 게시글 추천/비추천 레코드에 비관적 락 얻기
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT pr
    FROM PostReaction pr
    WHERE pr.memberId = :memberId
      AND pr.post.id = :postId
    """)
    Optional<PostReaction> findReactionForUpdate(
            @Param("memberId") Long memberId,
            @Param("postId") Long postId
    );
}
