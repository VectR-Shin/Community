package io.github.vectr.community.community.controller;

import io.github.vectr.community.community.api.tag.TagCommandService;
import io.github.vectr.community.community.dto.tag.TagCreateRequestDTO;
import io.github.vectr.community.community.dto.tag.TagResponseDTO;
import io.github.vectr.community.config.security.oauth2.user.CustomOidcUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class TagController {

    private final TagCommandService tagCommandService;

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
