package io.github.vectr.community.community.controller;

import io.github.vectr.community.community.api.tag.TagCommandService;
import io.github.vectr.community.community.api.tag.TagQueryService;
import io.github.vectr.community.community.dto.tag.TagCreateRequestDTO;
import io.github.vectr.community.community.dto.tag.TagResponseDTO;
import io.github.vectr.community.community.dto.tag.TagSummaryResponseDTO;
import io.github.vectr.community.config.security.oauth2.user.CustomOidcUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class TagController {

    private final TagQueryService tagQueryService;
    private final TagCommandService tagCommandService;

    // 게시판의 태그 전체 목록 조회
    @GetMapping("/boards/{boardId}/tags")
    public List<TagSummaryResponseDTO> getTags(
            @PathVariable @Positive Long boardId
    ) {
        return tagQueryService.getTags(boardId);
    }

    // 게시판에 태그 추가
    @PostMapping("/manager/boards/{boardId}/tags")
    @ResponseStatus(HttpStatus.CREATED)
    public TagResponseDTO createTag(
            @AuthenticationPrincipal CustomOidcUser principal,
            @PathVariable @Positive Long boardId,
            @RequestBody @Valid TagCreateRequestDTO tagCreateRequestDTO
    ) {
        return tagCommandService.createTag(principal.getMemberId(), boardId, tagCreateRequestDTO);
    }
}
