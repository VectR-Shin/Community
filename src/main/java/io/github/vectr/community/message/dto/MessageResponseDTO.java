package io.github.vectr.community.message.dto;

import io.github.vectr.community.member.api.dto.user.AuthorInfoDTO;
import io.github.vectr.community.message.entity.Message;
import io.github.vectr.community.message.enums.MessageType;

import java.time.Instant;

public record MessageResponseDTO(
        long messageId,
        MessageType messageType,
        long counterpartId,
        String counterpartNickname,
        boolean counterpartWithdrawn,
        String content,
        boolean isRead,
        Instant createdAt
) {
    public static MessageResponseDTO from(
            Message message,
            MessageType messageType,
            AuthorInfoDTO counterpartInfo
    ) {
        return new MessageResponseDTO(
                message.getId(),
                messageType,
                counterpartInfo.memberId(),
                counterpartInfo.withdrawn()
                        ? null
                        : counterpartInfo.nickname(),
                counterpartInfo.withdrawn(),
                message.getContent(),
                message.isRead(),
                message.getCreatedAt()
        );
    }
}