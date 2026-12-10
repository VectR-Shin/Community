package io.github.vectr.community.community.repository.jpa.systemNotice;

import io.github.vectr.community.community.entity.systemNotice.SystemNoticeView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface SystemNoticeViewRepository extends JpaRepository<SystemNoticeView, Long> {

    // 조회수 집계 이력이 존재하지 않는 경우 생성
    @Modifying
    @Query(value = """
            INSERT IGNORE INTO system_notice_view (
                system_notice_id,
                uuid,
                last_viewed_at
            )
            VALUES (
                :systemNoticeId,
                :uuid,
                :now
            )
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("systemNoticeId") Long systemNoticeId,
            @Param("uuid") String uuid,
            @Param("now") Instant now
    );

    // 조회수 중복 집계 방지 기간이 경과한 경우 갱신
    @Modifying
    @Query("""
            UPDATE SystemNoticeView snv
            SET snv.lastViewedAt = :now
            WHERE snv.systemNotice.id = :systemNoticeId
              AND snv.uuid = :uuid
              AND snv.lastViewedAt <= :threshold
            """)
    int updateIfExpired(
            @Param("systemNoticeId") Long systemNoticeId,
            @Param("uuid") String uuid,
            @Param("now") Instant now,
            @Param("threshold") Instant threshold
    );
}