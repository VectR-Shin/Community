package io.github.vectr.community.community.controller;

import io.github.vectr.community.common.cookie.ViewCookieManager;
import io.github.vectr.community.common.cookie.ViewCookieType;
import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.community.api.systemNotice.SystemNoticeCommandService;
import io.github.vectr.community.community.api.systemNotice.SystemNoticeQueryService;
import io.github.vectr.community.community.dto.systemNotice.SystemNoticeCreateRequestDTO;
import io.github.vectr.community.community.dto.systemNotice.SystemNoticeResponseDTO;
import io.github.vectr.community.community.dto.systemNotice.SystemNoticeSearchRequestDTO;
import io.github.vectr.community.community.dto.systemNotice.SystemNoticeSummaryResponseDTO;
import io.github.vectr.community.config.security.oauth2.user.CustomOidcUser;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequiredArgsConstructor
public class SystemNoticeController {

    private final ViewCookieManager viewCookieManager;

    private final SystemNoticeCommandService systemNoticeCommandService;
    private final SystemNoticeQueryService systemNoticeQueryService;

    @PostMapping("/admin/system-notices")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SystemNoticeResponseDTO> createSystemNotice(
            @AuthenticationPrincipal CustomOidcUser principal,
            @RequestBody @Valid SystemNoticeCreateRequestDTO systemNoticeCreateRequestDTO
    ) {
        SystemNoticeResponseDTO response = systemNoticeCommandService.createSystemNotice(principal.getMemberId(), systemNoticeCreateRequestDTO);

        URI location = URI.create("/system-notices/" + response.systemNoticeId());

        return ResponseEntity.created(location).body(response);
    }

    // 전체 공지글 검색 및 조회
    @GetMapping("/system-notices")
    public PageResponseDTO<SystemNoticeSummaryResponseDTO> searchSystemNotices(
            @ModelAttribute @Valid SystemNoticeSearchRequestDTO request,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "{validation.page.min}") int page,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "{validation.size.min}") @Max(value = 100, message = "{validation.size.max}") int size
    ) {
        return systemNoticeQueryService.searchSystemNotices(
                request,
                page,
                size
        );
    }

    // 전체 공지글 상세 정보 조회
    @GetMapping("/system-notices/{systemNoticeId}")
    public SystemNoticeResponseDTO getSystemNotice(
            @PathVariable @Positive Long systemNoticeId,
            @CookieValue(
                    name = "system_notice_view_uuid",
                    required = false
            ) String uuid,
            HttpServletResponse response
    ) {
        boolean issueCookie = !viewCookieManager.isValidUuid(uuid);

        if (issueCookie) {
            uuid = viewCookieManager.generateUuid();
        }

        SystemNoticeResponseDTO result =
                systemNoticeQueryService.getSystemNotice(systemNoticeId, uuid);

        if (issueCookie) {
            ResponseCookie cookie = viewCookieManager.createCookie(
                    ViewCookieType.SYSTEM_NOTICE,
                    uuid
            );

            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        }

        return result;
    }
}
