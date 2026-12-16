package io.github.vectr.community.community.repository.jpa.post;

import io.github.vectr.community.community.entity.post.Post;
import io.github.vectr.community.community.enums.PostType;
import io.github.vectr.community.community.repository.queryDSL.post.PostRepositoryCustom;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long>, PostRepositoryCustom {
    // postType(POST, NOTICE)에 해당하는 게시글을 id 로 찾기
    Optional<Post> findByIdAndPostTypeAndDeletedAtIsNull(Long postId, PostType postType);

    // 모든 종류(POST, NOTICE)의 게시글을 id 로 찾기
    Optional<Post> findByIdAndDeletedAtIsNull(Long postId);

    /*
        특정 사용자가 작성한 게시글 목록 조회
        삭제된 게시판의 게시글은 조회 안 함
        삭제된 게시글은 조회 안 함
        공지글도 포함
        paging 기능 포함
    */
    @Query(
            value = """
                SELECT p
                FROM Post p
                JOIN FETCH p.board b
                WHERE p.memberId = :memberId
                  AND p.postType = :postType
                  AND p.deletedAt IS NULL
                  AND b.deletedAt IS NULL
                """,
            countQuery = """
                SELECT COUNT(p)
                FROM Post p
                JOIN p.board b
                WHERE p.memberId = :memberId
                  AND p.postType = :postType
                  AND p.deletedAt IS NULL
                  AND b.deletedAt IS NULL
                """
    )

    Page<Post> findPostsByMemberIdAndPostType(
            @Param("memberId") Long memberId,
            @Param("postType") PostType postType,
            Pageable pageable);


    // 원자적 UPDATE로 댓글 수 증가
    @Modifying
    @Query("""
    UPDATE Post p
    SET p.commentCount = p.commentCount + 1
    WHERE p.id = :postId
      AND p.deletedAt IS NULL
    """)
    int incrementCommentCount(@Param("postId") Long postId);


    // 원자적 UPDATE 로 댓글 수 감소
    @Modifying
    @Query("""
            UPDATE Post p
            SET p.commentCount = p.commentCount - 1
            WHERE p.id = :postId
    """
    )
    int decrementCommentCount(Long postId);


    @Modifying
    @Query("""
    UPDATE Post p
    SET p.isPopular = true
    WHERE p.postType = io.github.vectr.community.community.enums.PostType.POST
      AND p.deletedAt IS NULL
      AND EXISTS (
          SELECT 1
          FROM Board b
          WHERE b.id = p.board.id
            AND b.deletedAt IS NULL
      )
      AND p.createdAt > :cutoff
      AND p.createdAt = p.updatedAt
      AND p.isPopular = false
      AND (
          p.viewCount
          + p.likeCount * 50
          - p.dislikeCount * 30
      ) >= :threshold
    """)
    int markPopularPosts(
            @Param("cutoff") Instant cutoff,
            @Param("threshold") long threshold
    );


    // 인기글 해제
    @Modifying
    @Query("""
    UPDATE Post p
    SET p.isPopular = false
    WHERE p.postType = io.github.vectr.community.community.enums.PostType.POST
      AND p.deletedAt IS NULL
      AND EXISTS (
          SELECT 1
          FROM Board b
          WHERE b.id = p.board.id
            AND b.deletedAt IS NULL
      )
      AND p.createdAt > :cutoff
      AND p.createdAt = p.updatedAt
      AND p.isPopular = true
      AND (
          p.viewCount
          + p.likeCount * 50
          - p.dislikeCount * 30
      ) < :threshold
    """)
    int unmarkPopularPosts(
            @Param("cutoff") Instant cutoff,
            @Param("threshold") long threshold
    );

    // 게시글 조회수 증가
    @Modifying(clearAutomatically = true)
    @Query("""
        UPDATE Post p
        SET p.viewCount = p.viewCount + 1
        WHERE p.id = :postId
          AND p.deletedAt IS NULL
        """)
    int incrementViewCount(@Param("postId") Long postId);

    // 특정 게시글에 대해 비관적 락을 얻기
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT p
    FROM Post p
    WHERE p.id = :postId
      AND p.postType = :postType
      AND p.deletedAt IS NULL
    """)
    Optional<Post> findByIdForUpdate(
            @Param("postId") Long postId,
            @Param("postType") PostType postType
    );
}
