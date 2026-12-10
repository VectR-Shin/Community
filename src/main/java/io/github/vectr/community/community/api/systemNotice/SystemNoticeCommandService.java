package io.github.vectr.community.community.api.systemNotice;

import io.github.vectr.community.community.dto.systemNotice.SystemNoticeCreateRequestDTO;
import io.github.vectr.community.community.dto.systemNotice.SystemNoticeResponseDTO;

public interface SystemNoticeCommandService {

    // 전체 공지글 생성
    SystemNoticeResponseDTO createSystemNotice(Long memberId, SystemNoticeCreateRequestDTO systemNoticeCreateRequestDTO);
}
