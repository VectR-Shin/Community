package io.github.vectr.community.community.api.notice;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.community.dto.notice.NoticeResponseDTO;
import io.github.vectr.community.community.dto.notice.NoticeSearchRequestDTO;
import io.github.vectr.community.community.dto.notice.NoticeSummaryResponseDTO;

public interface NoticeQueryService {

    // 게시판 공지글 목록 조회 및 검색
    PageResponseDTO<NoticeSummaryResponseDTO> getNotices(
            NoticeSearchRequestDTO requestDTO,
            int page,
            int size
    );

    // 게시판 공지글 상세 조회
    NoticeResponseDTO getNotice(
            Long noticeId,
            String uuid
    );
}