package io.github.vectr.community.community.api.notice;

import io.github.vectr.community.community.dto.notice.NoticeCreateRequestDTO;
import io.github.vectr.community.community.dto.notice.NoticeResponseDTO;

public interface NoticeCommandService {
    // 게시판 공지글 생성
    NoticeResponseDTO createNotice(Long memberId, Long boardId, NoticeCreateRequestDTO noticeCreateRequestDTO);
}
