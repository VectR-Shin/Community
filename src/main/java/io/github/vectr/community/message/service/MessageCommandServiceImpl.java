package io.github.vectr.community.message.service;

import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.community.api.board.BoardSuspensionQueryService;
import io.github.vectr.community.community.api.boardManager.BoardManagerQueryService;
import io.github.vectr.community.log.api.LogCommandService;
import io.github.vectr.community.log.enums.LogActionType;
import io.github.vectr.community.log.enums.LogActorRole;
import io.github.vectr.community.log.enums.LogTargetType;
import io.github.vectr.community.member.api.dto.user.AuthorInfoDTO;
import io.github.vectr.community.member.api.service.block.BlockQueryService;
import io.github.vectr.community.member.api.service.suspension.SuspensionQueryService;
import io.github.vectr.community.member.api.service.user.UserQueryService;
import io.github.vectr.community.member.dto.user.UserResponseDTO;
import io.github.vectr.community.member.enums.MemberRole;
import io.github.vectr.community.message.api.MessageCommandService;
import io.github.vectr.community.message.dto.MessageCreateRequestDTO;
import io.github.vectr.community.message.dto.MessageResponseDTO;
import io.github.vectr.community.message.entity.Message;
import io.github.vectr.community.message.enums.MessageType;
import io.github.vectr.community.message.exception.MessageErrorCode;
import io.github.vectr.community.message.repository.jpa.MessageRepository;
import io.github.vectr.community.notification.api.NotificationCommandService;
import io.github.vectr.community.notification.dto.NotificationCreateRequestDTO;
import io.github.vectr.community.notification.enums.NotificationActionType;
import io.github.vectr.community.notification.enums.NotificationTargetType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class MessageCommandServiceImpl implements MessageCommandService {

    private final MessageRepository messageRepository;

    private final UserQueryService userQueryService;
    private final SuspensionQueryService suspensionQueryService;
    private final BlockQueryService blockQueryService;

    private final BoardManagerQueryService boardManagerQueryService;
    private final BoardSuspensionQueryService boardSuspensionQueryService;

    private final NotificationCommandService notificationCommandService;
    private final LogCommandService logCommandService;

    // 메시지 전송
    @Override
    @Transactional
    public MessageResponseDTO createMessage(
            Long memberId,
            MessageCreateRequestDTO request
    ) {
        Long receiverId = request.receiverId();

        // 발신자 유효성 확인
        UserResponseDTO sender = userQueryService.getActiveUserInfo(memberId);

        // 발신자의 전역 활동 정지 여부 확인
        suspensionQueryService.validateNotBanned(memberId);

        // 자신에게 메시지 전송 불가
        if (Objects.equals(memberId, receiverId)) {
            throw new BusinessException(MessageErrorCode.SELF_MESSAGE_NOT_ALLOWED);
        }

        // 수신자 유효성 확인
        UserResponseDTO receiver = userQueryService.getActiveUserInfo(receiverId);

        // 양방향 차단 관계 검증
        blockQueryService.validateBlockBetween(memberId, receiverId);

        // 메시지 전송 권한 검증
        LogActorRole actorRole = validateMessagePermission(
                memberId,
                sender.role(),
                receiver.role()
        );

        // 게시판 활동 정지 여부 검증
        validateBoardSuspension(memberId, receiverId);

        // 메시지 생성 및 저장
        Message message = new Message(
                memberId,
                receiverId,
                request.content()
        );

        Message savedMessage = messageRepository.save(message);

        // 메시지 수신 알림 생성
        createMessageNotification(savedMessage);

        // 행위 로그 생성
        createMessageLog(savedMessage, actorRole);

        // 응답 DTO 생성
        AuthorInfoDTO authorInfo = new AuthorInfoDTO(
                receiverId,
                receiver.nickname(),
                false
        );

        return MessageResponseDTO.from(
                savedMessage,
                MessageType.SENT,
                authorInfo
        );
    }

    // 메시지 읽음 처리
    @Override
    @Transactional
    public void readMessage(Long memberId, Long messageId) {
        int updatedCount = messageRepository.readMessage(
                messageId,
                memberId
        );

        if (updatedCount == 0) {
            if (!messageRepository.existsByIdAndReceiverId(messageId, memberId)) {
                throw new BusinessException(MessageErrorCode.MESSAGE_NOT_FOUND);
            }
        }
    }

    // 전체 메시지 읽음 처리
    @Override
    @Transactional
    public void readAllMessages(Long memberId) {
        messageRepository.readAllMessages(memberId);
    }

    // 메시지 전송 권한 검증
    private LogActorRole validateMessagePermission(
            Long memberId,
            MemberRole senderRole,
            MemberRole receiverRole
    ) {
        if (receiverRole != MemberRole.ADMIN) {
            return LogActorRole.USER;
        }

        if (senderRole == MemberRole.ADMIN) {
            return LogActorRole.ADMIN;
        }

        if (boardManagerQueryService.isManager(memberId)) {
            return LogActorRole.MANAGER;
        }

        throw new BusinessException(
                MessageErrorCode.MESSAGE_ACCESS_DENIED
        );
    }

    // 수신자가 관리하는 게시판의 활동 정지 여부 검증
    private void validateBoardSuspension(
            Long senderId,
            Long receiverId
    ) {
        boardManagerQueryService.findManagedBoardId(receiverId)
                .ifPresent(boardId ->
                        boardSuspensionQueryService.validateNotBanned(
                                senderId,
                                boardId
                        )
                );
    }

    // 메시지 수신 알림 생성
    private void createMessageNotification(Message message) {
        notificationCommandService.createNotification(
                message.getReceiverId(),
                new NotificationCreateRequestDTO(
                        null,
                        NotificationActionType.RECEIVE,
                        "새로운 메시지가 도착했습니다.",
                        NotificationTargetType.MESSAGE,
                        message.getId()
                )
        );
    }

    // 메시지 전송 로그 생성
    private void createMessageLog(
            Message message,
            LogActorRole actorRole
    ) {
        logCommandService.createLog(
                message.getSenderId(),
                actorRole,
                null,
                message.getId(),
                LogTargetType.MESSAGE,
                LogActionType.SEND,
                "메시지 전송"
        );
    }
}