package io.github.vectr.community.community.controller;

import io.github.vectr.community.common.cookie.ViewCookieManager;
import io.github.vectr.community.common.cookie.ViewCookieType;
import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.community.api.notice.NoticeCommandService;
import io.github.vectr.community.community.api.notice.NoticeQueryService;
import io.github.vectr.community.community.dto.notice.NoticeCreateRequestDTO;
import io.github.vectr.community.community.dto.notice.NoticeResponseDTO;
import io.github.vectr.community.community.dto.notice.NoticeSearchRequestDTO;
import io.github.vectr.community.community.dto.notice.NoticeSummaryResponseDTO;
import io.github.vectr.community.config.security.oauth2.user.CustomOidcUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeQueryService noticeQueryService;
    private final NoticeCommandService noticeCommandService;

    private final ViewCookieManager viewCookieManager;

    // MANAGER 의 게시판 공지글 작성
    @PostMapping("/manager/boards/{boardId}/notices")
    public ResponseEntity<NoticeResponseDTO> createNotice(
            @AuthenticationPrincipal CustomOidcUser principal,
            @PathVariable @Positive Long boardId,
            @RequestBody @Valid NoticeCreateRequestDTO noticeCreateRequestDTO
    ) {
        NoticeResponseDTO response = noticeCommandService.createNotice(
                principal.getMemberId(),
                boardId,
                noticeCreateRequestDTO
        );

        URI location = URI.create("/notices/" + response.noticeId());

        return ResponseEntity.created(location).body(response);
    }

    // 게시판 공지글 목록 조회 및 검색
    @GetMapping("/notices")
    public PageResponseDTO<NoticeSummaryResponseDTO> getNotices(
            @ModelAttribute @Valid NoticeSearchRequestDTO requestDTO,

            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "{validation.page.min}")
            int page,

            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "{validation.size.min}")
            @Max(value = 100, message = "{validation.size.max}")
            int size
    ) {
        return noticeQueryService.getNotices(
                requestDTO,
                page,
                size
        );
    }

    // 게시판 공지글 상세 조회
    @GetMapping("/notices/{noticeId}")
    public ResponseEntity<NoticeResponseDTO> getNotice(
            @PathVariable @Positive Long noticeId,

            @CookieValue(
                    name = "post_view_uuid",
                    required = false
            )
            String uuid
    ) {
        // UUID 쿠키 유효성 확인
        boolean newCookie = !viewCookieManager.isValidUuid(uuid);

        // 유효한 UUID 가 존재하지 않는 경우 신규 생성
        if (newCookie) {
            uuid = viewCookieManager.generateUuid();
        }

        // 게시판 공지글 상세 조회
        NoticeResponseDTO response =
                noticeQueryService.getNotice(noticeId, uuid);

        // 신규 UUID 쿠키 발급
        if (newCookie) {
            ResponseCookie cookie = viewCookieManager.createCookie(
                    ViewCookieType.POST,
                    uuid
            );

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, cookie.toString())
                    .body(response);
        }

        return ResponseEntity.ok(response);
    }
}
