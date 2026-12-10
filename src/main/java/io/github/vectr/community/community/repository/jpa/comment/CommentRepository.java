package io.github.vectr.community.community.repository.jpa.comment;

import io.github.vectr.community.community.entity.comment.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    // 유효한 댓글 단건 조회
    Optional<Comment> findByIdAndDeletedAtIsNull(Long commentId);

    // 특정 게시글의 유효한 최상위 댓글 단건 조회
    Optional<Comment> findByIdAndPostIdAndDeletedAtIsNullAndParentIsNull(Long commentId, Long postId);

    // 부모 댓글의 대댓글 수 증가
    @Modifying
    @Query("""
            UPDATE Comment c
            SET c.replyCount = c.replyCount + 1
            WHERE c.id = :commentId
              AND c.deletedAt IS NULL
    """)
    int incrementReplyCount(@Param("commentId") Long commentId);
}
