package io.github.vectr.community.community.api.systemNotice;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.community.dto.systemNotice.SystemNoticeResponseDTO;
import io.github.vectr.community.community.dto.systemNotice.SystemNoticeSearchRequestDTO;
import io.github.vectr.community.community.dto.systemNotice.SystemNoticeSummaryResponseDTO;

public interface SystemNoticeQueryService {

    // 전체 공지글 목록 검색 및 조회
    PageResponseDTO<SystemNoticeSummaryResponseDTO> searchSystemNotices(
            SystemNoticeSearchRequestDTO request,
            int page, int size
    );

    // 전체 공지글 상세 조회
    SystemNoticeResponseDTO getSystemNotice(
            Long systemNoticeId, String uuid
    );
}
