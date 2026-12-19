package io.github.vectr.community.notification.service;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.common.exception.CommonErrorCode;
import io.github.vectr.community.common.validation.SearchValidator;
import io.github.vectr.community.member.api.dto.user.AuthorInfoDTO;
import io.github.vectr.community.member.api.service.user.UserQueryService;
import io.github.vectr.community.notification.api.SystemNotificationQueryService;
import io.github.vectr.community.notification.dto.SystemNotificationResponseDTO;
import io.github.vectr.community.notification.dto.SystemNotificationSearchRequestDTO;
import io.github.vectr.community.notification.entity.SystemNotification;
import io.github.vectr.community.notification.enums.SystemNotificationKeywordType;
import io.github.vectr.community.notification.repository.SystemNotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SystemNotificationQueryServiceImpl
        implements SystemNotificationQueryService {

    private final SystemNotificationRepository systemNotificationRepository;
    private final UserQueryService userQueryService;

    // 시스템 알림 목록 조회 및 검색
    @Override
    public PageResponseDTO<SystemNotificationResponseDTO> searchSystemNotifications(
            SystemNotificationSearchRequestDTO request,
            int page,
            int size
    ) {
        // 1. 검색 시간 범위 검증
        SearchValidator.validateTimeRange(
                request.startAt(),
                request.endAt()
        );

        // 2. 검색어 정규화
        String keyword = SearchValidator.normalizeKeyword(
                request.keyword()
        );

        // 3. 검색어 유형 검증
        SearchValidator.validateKeywordType(
                keyword,
                request.keywordType()
        );

        // 4. 검색 조건에 해당하는 발송자 ID 목록 조회
        List<Long> senderIds = keyword == null
                ? null
                : resolveSenderIds(request.keywordType(), keyword);

        // 5. 페이지네이션 조건 생성
        Pageable pageable = PageRequest.of(page, size);

        // 6. 시스템 알림 전송 이력 조회
        Page<SystemNotification> notifications =
                systemNotificationRepository.search(
                        request.startAt(),
                        request.endAt(),
                        senderIds,
                        pageable
                );

        // 7. 조회된 시스템 알림의 발송자 ID 추출
        List<Long> notificationSenderIds = notifications.getContent()
                .stream()
                .map(SystemNotification::getSenderId)
                .distinct()
                .toList();

        // 8. 발송자 정보 벌크 조회 및 Map 변환
        Map<Long, AuthorInfoDTO> authorInfoMap =
                userQueryService.getAuthorInfoList(notificationSenderIds)
                        .stream()
                        .collect(Collectors.toMap(
                                AuthorInfoDTO::memberId,
                                Function.identity()
                        ));

        // 9. 응답 DTO 변환
        Page<SystemNotificationResponseDTO> content =
                notifications.map(notification -> {
                    AuthorInfoDTO authorInfo =
                            authorInfoMap.get(notification.getSenderId());

                    if (authorInfo == null) {
                        throw new BusinessException(
                                CommonErrorCode.INTERNAL_SERVER_ERROR
                        );
                    }

                    return SystemNotificationResponseDTO.from(
                            notification,
                            authorInfo.nickname(),
                            authorInfo.withdrawn()
                    );
                });

        // 10. 페이지 응답 DTO 생성 및 반환
        return PageResponseDTO.from(content);
    }

    // 검색 조건에 해당하는 발송자 ID 목록 조회
    private List<Long> resolveSenderIds(
            SystemNotificationKeywordType keywordType,
            String keyword
    ) {
        return switch (keywordType) {
            case ID -> List.of(
                    SearchValidator.parsePositiveLong(keyword)
            );

            case NICKNAME ->
                    userQueryService.findAllMemberIdsByNickname(keyword);
        };
    }
}