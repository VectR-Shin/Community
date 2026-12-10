package io.github.vectr.community.community.controller;

import io.github.vectr.community.community.api.comment.CommentCommandService;
import io.github.vectr.community.community.dto.comment.CommentCreateRequestDTO;
import io.github.vectr.community.community.dto.comment.CommentResponseDTO;
import io.github.vectr.community.config.security.oauth2.user.CustomOidcUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequiredArgsConstructor
public class CommentController {

    private final CommentCommandService commentCommandService;

    // 댓글, 대댓글 생성
    @PostMapping("/comments")
    public ResponseEntity<CommentResponseDTO> createComment(
            @AuthenticationPrincipal CustomOidcUser principal,
            @RequestBody @Valid CommentCreateRequestDTO commentCreateRequestDTO
    ) {
        CommentResponseDTO commentResponseDTO
                = commentCommandService.createComment(
                        principal.getMemberId(),
                        commentCreateRequestDTO
                );

        URI location = URI.create("/comments/" + commentResponseDTO.commentId());

        return ResponseEntity.created(location).body(commentResponseDTO);
    }
}
