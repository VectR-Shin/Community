package io.github.vectr.community.community.repository.jpa.comment;

import io.github.vectr.community.community.entity.comment.Comment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    // 유효한 댓글 단건 조회
    Optional<Comment> findByIdAndDeletedAtIsNull(Long commentId);


    // 특정 게시글의 유효한 최상위 댓글 단건 조회
    Optional<Comment> findByIdAndPostIdAndDeletedAtIsNullAndParentIsNull(Long commentId, Long postId);


    // 특정 게시글의 유효한 최상위 댓글 조회 및 비관적 쓰기 락 획득
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT c
    FROM Comment c
    WHERE c.id = :commentId
      AND c.post.id = :postId
      AND c.deletedAt IS NULL
      AND c.parent IS NULL
    """)
    Optional<Comment> findParentCommentForUpdate(
            @Param("commentId") Long commentId,
            @Param("postId") Long postId
    );

    // 부모 댓글의 대댓글 수 증가
    @Modifying
    @Query("""
            UPDATE Comment c
            SET c.replyCount = c.replyCount + 1
            WHERE c.id = :commentId
              AND c.deletedAt IS NULL
    """)
    int incrementReplyCount(@Param("commentId") Long commentId);


    // 인기 댓글 선정
    @Modifying
    @Query("""
    UPDATE Comment c
    SET c.popular = true
    WHERE c.deletedAt IS NULL
      AND EXISTS (
          SELECT 1
          FROM Post p
          JOIN p.board b
          WHERE p.id = c.post.id
            AND p.deletedAt IS NULL
            AND b.deletedAt IS NULL
      )
      AND c.createdAt > :cutoff
      AND c.createdAt = c.updatedAt
      AND c.popular = false
      AND (
          c.likeCount * 10
          - c.dislikeCount * 3
      ) >= :threshold
    """)
    int markPopularComments(
            @Param("cutoff") Instant cutoff,
            @Param("threshold") long threshold
    );


    // 인기 댓글 해제
    @Modifying
    @Query("""
    UPDATE Comment c
    SET c.popular = false
    WHERE c.deletedAt IS NULL
      AND EXISTS (
          SELECT 1
          FROM Post p
          JOIN p.board b
          WHERE p.id = c.post.id
            AND p.deletedAt IS NULL
            AND b.deletedAt IS NULL
      )
      AND c.createdAt > :cutoff
      AND c.createdAt = c.updatedAt
      AND c.popular = true
      AND (
          c.likeCount * 10
          - c.dislikeCount * 3
      ) < :threshold
    """)
    int unmarkPopularComments(
            @Param("cutoff") Instant cutoff,
            @Param("threshold") long threshold
    );
}
