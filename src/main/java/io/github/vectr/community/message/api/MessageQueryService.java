package io.github.vectr.community.message.api;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.message.dto.MessageResponseDTO;
import io.github.vectr.community.message.dto.MessageSearchRequestDTO;

public interface MessageQueryService {

    // 메시지 목록 조회 및 검색
    PageResponseDTO<MessageResponseDTO> getMessages(
            Long memberId,
            MessageSearchRequestDTO request,
            int page,
            int size
    );
}