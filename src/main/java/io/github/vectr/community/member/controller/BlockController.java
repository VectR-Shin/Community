package io.github.vectr.community.member.controller;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.config.security.oauth2.user.CustomOidcUser;
import io.github.vectr.community.member.api.service.block.BlockCommandService;
import io.github.vectr.community.member.api.service.block.BlockQueryService;
import io.github.vectr.community.member.dto.block.BlockCreateRequestDTO;
import io.github.vectr.community.member.dto.block.BlockedUserResponseDTO;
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
public class BlockController {

    private final BlockQueryService blockQueryService;
    private final BlockCommandService blockCommandService;

    // 차단한 사용자 목록 조회
    @GetMapping("/blocks")
    public PageResponseDTO<BlockedUserResponseDTO> getBlockedUsers(
            @AuthenticationPrincipal CustomOidcUser principal,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "{validation.page.min}") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "{validation.size.min}") @Max(value = 100, message = "{validation.size.max}") int size
    ) {
        return blockQueryService.getBlockedUsers(
                principal.getMemberId(),
                page, size
        );
    }

    // 사용자 차단
    @PostMapping("/blocks")
    @ResponseStatus(HttpStatus.CREATED)
    public BlockedUserResponseDTO createBlock(
            @AuthenticationPrincipal CustomOidcUser principal,
            @RequestBody @Valid BlockCreateRequestDTO blockCreateRequestDTO
    ) {
        return blockCommandService.createBlock(
                principal.getMemberId(),
                blockCreateRequestDTO
        );
    }

    // 사용자 차단 해제
    @DeleteMapping("/blocks/{blockedUserId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBlock(
            @AuthenticationPrincipal CustomOidcUser principal,
            @PathVariable @Positive Long blockedUserId
    ) {
        blockCommandService.deleteBlock(
                principal.getMemberId(),
                blockedUserId
        );
    }
}