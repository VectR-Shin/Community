package io.github.vectr.community.community.repository.queryDSL.systemNotice;

import io.github.vectr.community.community.entity.systemNotice.SystemNotice;
import io.github.vectr.community.community.enums.SystemNoticeKeywordType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SystemNoticeRepositoryCustom {
    // 전체 공지글 검색 및 조회
    Page<SystemNotice> searchSystemNotices(
            String keyword,
            SystemNoticeKeywordType keywordType,
            Pageable pageable
    );
}
