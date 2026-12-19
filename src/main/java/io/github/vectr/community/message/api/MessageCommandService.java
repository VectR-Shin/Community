package io.github.vectr.community.message.api;

import io.github.vectr.community.message.dto.MessageCreateRequestDTO;
import io.github.vectr.community.message.dto.MessageResponseDTO;

public interface MessageCommandService {

    // 메시지 전송
    MessageResponseDTO createMessage(
            Long memberId,
            MessageCreateRequestDTO request
    );

    // 메시지 읽음 처리
    void readMessage(Long memberId, Long messageId);

    // 전체 메시지 읽음 처리
    void readAllMessages(Long memberId);
}