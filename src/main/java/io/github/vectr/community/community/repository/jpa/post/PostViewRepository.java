package io.github.vectr.community.community.repository.jpa.post;

import io.github.vectr.community.community.entity.post.PostView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface PostViewRepository extends JpaRepository<PostView, Long> {

    // 조회수 집계 이력이 존재하지 않는 경우 생성
    @Modifying
    @Query(value = """
            INSERT IGNORE INTO post_view (
                post_id,
                uuid,
                last_viewed_at
            )
            VALUES (
                :postId,
                :uuid,
                :now
            )
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("postId") Long postId,
            @Param("uuid") String uuid,
            @Param("now") Instant now
    );

    // 조회수 중복 집계 방지 기간이 경과한 경우 갱신
    @Modifying
    @Query("""
            UPDATE PostView pv
            SET pv.lastViewedAt = :now
            WHERE pv.post.id = :postId
              AND pv.uuid = :uuid
              AND pv.lastViewedAt <= :threshold
            """)
    int updateIfExpired(
            @Param("postId") Long postId,
            @Param("uuid") String uuid,
            @Param("now") Instant now,
            @Param("threshold") Instant threshold
    );
}
