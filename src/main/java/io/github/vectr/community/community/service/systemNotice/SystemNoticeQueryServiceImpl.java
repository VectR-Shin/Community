package io.github.vectr.community.community.service.systemNotice;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.common.exception.CommonErrorCode;
import io.github.vectr.community.common.validation.SearchValidator;
import io.github.vectr.community.community.api.systemNotice.SystemNoticeQueryService;
import io.github.vectr.community.community.dto.systemNotice.SystemNoticeResponseDTO;
import io.github.vectr.community.community.dto.systemNotice.SystemNoticeSearchRequestDTO;
import io.github.vectr.community.community.dto.systemNotice.SystemNoticeSummaryResponseDTO;
import io.github.vectr.community.community.entity.systemNotice.SystemNotice;
import io.github.vectr.community.community.exception.SystemNoticeErrorCode;
import io.github.vectr.community.community.repository.jpa.systemNotice.SystemNoticeRepository;
import io.github.vectr.community.community.repository.jpa.systemNotice.SystemNoticeViewRepository;
import io.github.vectr.community.member.api.dto.user.AuthorInfoDTO;
import io.github.vectr.community.member.api.service.user.UserQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SystemNoticeQueryServiceImpl implements SystemNoticeQueryService {

    private final SystemNoticeRepository systemNoticeRepository;
    private final SystemNoticeViewRepository systemNoticeViewRepository;

    private final UserQueryService userQueryService;

    @Value("${community.view.deduplication-period}")
    private Duration deduplicationPeriod;

    // 전체 공지글 목록 검색 및 조회
    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<SystemNoticeSummaryResponseDTO> searchSystemNotices(
            SystemNoticeSearchRequestDTO request,
            int page,
            int size
    ) {
        // 1. 검색어 정규화
        String keyword = SearchValidator.normalizeKeyword(
                request.keyword()
        );

        // 2. 검색어 유형 검증
        SearchValidator.validateKeywordType(
                keyword,
                request.keywordType()
        );

        // 3. 페이지네이션 조건 생성
        Pageable pageable = PageRequest.of(page, size);

        // 4. 전체 공지글 검색 및 조회
        Page<SystemNotice> systemNotices =
                systemNoticeRepository.searchSystemNotices(
                        keyword,
                        request.keywordType(),
                        pageable
                );

        // 5. 작성자 ID 추출 및 중복 제거
        List<Long> authorIds = systemNotices.getContent()
                .stream()
                .map(SystemNotice::getMemberId)
                .distinct()
                .toList();

        // 6. 작성자 정보 벌크 조회 및 Map 변환
        Map<Long, AuthorInfoDTO> authorInfoMap =
                userQueryService.getAuthorInfoList(authorIds)
                        .stream()
                        .collect(Collectors.toMap(
                                AuthorInfoDTO::memberId,
                                Function.identity()
                        ));

        // 7. 응답 DTO 변환
        Page<SystemNoticeSummaryResponseDTO> content =
                systemNotices.map(systemNotice -> {
                    AuthorInfoDTO authorInfo =
                            authorInfoMap.get(systemNotice.getMemberId());

                    if (authorInfo == null) {
                        throw new BusinessException(
                                CommonErrorCode.INTERNAL_SERVER_ERROR
                        );
                    }

                    return SystemNoticeSummaryResponseDTO.from(
                            systemNotice,
                            authorInfo.nickname(),
                            authorInfo.withdrawn()
                    );
                });

        // 8. 페이지 응답 DTO 생성 및 반환
        return PageResponseDTO.from(content);
    }

    // 전체 공지글 상세 조회
    @Override
    @Transactional
    public SystemNoticeResponseDTO getSystemNotice(
            Long systemNoticeId,
            String uuid
    ) {
        // 유효한 전체 공지글 조회
        SystemNotice systemNotice =
                findValidSystemNotice(systemNoticeId);

        // 조회수 집계
        boolean viewCounted =
                countView(systemNoticeId, uuid);

        // 조회수가 증가한 경우 전체 공지글 재조회
        if (viewCounted) {
            systemNotice = findValidSystemNotice(systemNoticeId);
        }

        // 작성자 정보 조회
        AuthorInfoDTO authorInfo =
                userQueryService.getAuthorInfo(systemNotice.getMemberId());

        // 응답 DTO 생성
        return SystemNoticeResponseDTO.from(
                systemNotice,
                authorInfo.withdrawn()
                        ? null
                        : authorInfo.nickname(),
                authorInfo.withdrawn()
        );
    }

    // 조회수 집계 여부 결정 및 집계 기록 갱신
    private boolean registerView(
            Long systemNoticeId, String uuid
    ) {
        Instant now = Instant.now();
        Instant threshold = now.minus(deduplicationPeriod);

        // 최초 조회 기록 생성
        int inserted = systemNoticeViewRepository.insertIfAbsent(
                systemNoticeId, uuid, now
        );

        // 최초 조회가 맞으면 1, 기존 조회 이력이 있다면 0
        if (inserted == 1) {
            return true;
        }

        // 기존 조회 기록의 집계 유효기간 확인 및 갱신
        int updated = systemNoticeViewRepository.updateIfExpired(
                systemNoticeId,
                uuid,
                now,
                threshold
        );

        return updated == 1;
    }

    // 유효한 전체 공지글 조회
    private SystemNotice findValidSystemNotice(Long systemNoticeId) {
        return systemNoticeRepository
                .findByIdAndDeletedAtIsNull(systemNoticeId)
                .orElseThrow(() ->
                        new BusinessException(
                                SystemNoticeErrorCode.SYSTEM_NOTICE_NOT_FOUND
                        )
                );
    }

    // 전체 공지글 조회수 집계
    private boolean countView(Long systemNoticeId, String uuid) {
        // 조회 기록 등록 및 갱신
        if (!registerView(systemNoticeId, uuid)) {
            return false;
        }

        // 조회수 증가
        int updated = systemNoticeRepository
                .incrementViewCount(systemNoticeId);

        if (updated == 0) {
            throw new BusinessException(
                    SystemNoticeErrorCode.SYSTEM_NOTICE_NOT_FOUND
            );
        }

        return true;
    }
}