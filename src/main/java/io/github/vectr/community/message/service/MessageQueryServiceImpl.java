package io.github.vectr.community.message.service;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.common.exception.CommonErrorCode;
import io.github.vectr.community.common.validation.SearchValidator;
import io.github.vectr.community.member.api.dto.user.AuthorInfoDTO;
import io.github.vectr.community.member.api.service.user.UserQueryService;
import io.github.vectr.community.message.api.MessageQueryService;
import io.github.vectr.community.message.dto.MessageResponseDTO;
import io.github.vectr.community.message.dto.MessageSearchRequestDTO;
import io.github.vectr.community.message.entity.Message;
import io.github.vectr.community.message.enums.MessageType;
import io.github.vectr.community.message.exception.MessageErrorCode;
import io.github.vectr.community.message.repository.jpa.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageQueryServiceImpl implements MessageQueryService {

    private final MessageRepository messageRepository;
    private final UserQueryService userQueryService;

    // 메시지 목록 조회 및 검색
    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<MessageResponseDTO> getMessages(
            Long memberId,
            MessageSearchRequestDTO request,
            int page,
            int size
    ) {
        String nickname = SearchValidator.normalizeKeyword(
                request.nickname()
        );

        validateSearchCondition(
                request.messageType(),
                request.isRead()
        );

        Pageable pageable = PageRequest.of(page, size);

        // 닉네임 검색 조건에 해당하는 회원 ID 조회
        List<Long> counterpartIds = null;

        if (nickname != null) {
            counterpartIds = userQueryService
                    .findAllMemberIdsByNickname(nickname);

            if (counterpartIds.isEmpty()) {
                return PageResponseDTO.from(
                        Page.<MessageResponseDTO>empty(pageable)
                );
            }
        }

        // 메시지 목록 조회 및 검색
        Page<Message> messages = messageRepository.searchMessages(
                memberId,
                request.messageType(),
                request.isRead(),
                counterpartIds,
                pageable
        );

        // 메시지 상대방의 회원 ID 추출 및 중복 제거
        List<Long> memberIds = messages.getContent().stream()
                .map(message -> getCounterpartId(message, memberId))
                .distinct()
                .toList();

        // 메시지 상대방의 회원 정보 일괄 조회
        Map<Long, AuthorInfoDTO> authorInfoMap =
                userQueryService.getAuthorInfoList(memberIds)
                        .stream()
                        .collect(Collectors.toMap(
                                AuthorInfoDTO::memberId,
                                Function.identity()
                        ));

        // 응답 DTO 생성
        Page<MessageResponseDTO> response = messages.map(message -> {
            MessageType messageType = getMessageType(
                    message,
                    memberId
            );

            Long counterpartId = getCounterpartId(
                    message,
                    memberId
            );

            AuthorInfoDTO authorInfo = authorInfoMap.get(counterpartId);

            if (authorInfo == null) {
                throw new BusinessException(
                        CommonErrorCode.INTERNAL_SERVER_ERROR
                );
            }

            return MessageResponseDTO.from(
                    message,
                    messageType,
                    authorInfo
            );
        });

        return PageResponseDTO.from(response);
    }

    // 메시지 검색 조건 검증
    private void validateSearchCondition(
            MessageType messageType,
            Boolean isRead
    ) {
        if (isRead != null && messageType != MessageType.RECEIVED) {
            throw new BusinessException(
                    MessageErrorCode.INVALID_MESSAGE_SEARCH_CONDITION
            );
        }
    }

    // 현재 사용자 기준 메시지 전송·수신 여부 확인
    private MessageType getMessageType(
            Message message,
            Long memberId
    ) {
        return Objects.equals(message.getSenderId(), memberId)
                ? MessageType.SENT
                : MessageType.RECEIVED;
    }

    // 메시지 상대방의 회원 ID 확인
    private Long getCounterpartId(
            Message message,
            Long memberId
    ) {
        return Objects.equals(message.getSenderId(), memberId)
                ? message.getReceiverId()
                : message.getSenderId();
    }
}