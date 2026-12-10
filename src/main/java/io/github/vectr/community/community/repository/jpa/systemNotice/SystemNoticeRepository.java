package io.github.vectr.community.community.repository.jpa.systemNotice;

import io.github.vectr.community.community.entity.systemNotice.SystemNotice;
import io.github.vectr.community.community.repository.queryDSL.systemNotice.SystemNoticeRepositoryCustom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SystemNoticeRepository extends JpaRepository<SystemNotice, Long>, SystemNoticeRepositoryCustom {

    // 삭제되지 않은 전체 공지글 조회
    Optional<SystemNotice> findByIdAndDeletedAtIsNull(Long id);

    // 전체 공지글 조회수 증가
    @Modifying(clearAutomatically = true)
    @Query("""
            UPDATE SystemNotice sn
            SET sn.viewCount = sn.viewCount + 1
            WHERE sn.id = :systemNoticeId
              AND sn.deletedAt IS NULL
        """)
    int incrementViewCount(
            @Param("systemNoticeId") Long systemNoticeId
    );
}
