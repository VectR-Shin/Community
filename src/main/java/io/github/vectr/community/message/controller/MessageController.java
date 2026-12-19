package io.github.vectr.community.message.controller;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.config.security.oauth2.user.CustomOidcUser;
import io.github.vectr.community.message.api.MessageCommandService;
import io.github.vectr.community.message.api.MessageQueryService;
import io.github.vectr.community.message.dto.MessageCreateRequestDTO;
import io.github.vectr.community.message.dto.MessageResponseDTO;
import io.github.vectr.community.message.dto.MessageSearchRequestDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class MessageController {

    private final MessageQueryService messageQueryService;
    private final MessageCommandService messageCommandService;

    // 메시지 목록 조회 및 검색
    @GetMapping("/messages")
    public PageResponseDTO<MessageResponseDTO> getMessages(
            @AuthenticationPrincipal CustomOidcUser principal,

            @ModelAttribute @Valid
            MessageSearchRequestDTO request,

            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "{validation.page.min}")
            int page,

            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "{validation.size.min}")
            @Max(value = 100, message = "{validation.size.max}")
            int size
    ) {
        return messageQueryService.getMessages(
                principal.getMemberId(),
                request,
                page,
                size
        );
    }

    // 메시지 전송
    @PostMapping("/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponseDTO createMessage(
            @AuthenticationPrincipal CustomOidcUser principal,
            @RequestBody @Valid MessageCreateRequestDTO request
    ) {
        return messageCommandService.createMessage(
                principal.getMemberId(),
                request
        );
    }

    // 메시지 읽음 처리
    @PatchMapping("/messages/{messageId}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void readMessage(
            @AuthenticationPrincipal CustomOidcUser principal,
            @PathVariable @Positive Long messageId
    ) {
        messageCommandService.readMessage(
                principal.getMemberId(),
                messageId
        );
    }

    // 모든 메시지 읽음 처리
    @PatchMapping("/messages/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void readAllMessages(
            @AuthenticationPrincipal CustomOidcUser principal
    ) {
        messageCommandService.readAllMessages(
                principal.getMemberId()
        );
    }
}