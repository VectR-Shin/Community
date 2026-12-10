package io.github.vectr.community.community.controller;

import io.github.vectr.community.community.api.notice.NoticeCommandService;
import io.github.vectr.community.community.dto.notice.NoticeCreateRequestDTO;
import io.github.vectr.community.community.dto.notice.NoticeResponseDTO;
import io.github.vectr.community.config.security.oauth2.user.CustomOidcUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeCommandService noticeCommandService;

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
}
