package io.github.vectr.community.community.controller;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.community.api.post.PostCommandService;
import io.github.vectr.community.community.api.post.PostQueryService;
import io.github.vectr.community.community.dto.post.PostCreateRequestDTO;
import io.github.vectr.community.community.dto.post.PostResponseDTO;
import io.github.vectr.community.community.dto.post.PostSearchRequestDTO;
import io.github.vectr.community.community.dto.post.PostSummaryResponseDTO;
import io.github.vectr.community.config.security.oauth2.user.CustomOidcUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequiredArgsConstructor
public class PostController {

    private final PostQueryService postQueryService;
    private final PostCommandService postCommandService;

    // 내가 작성한 게시글 목록 조회
    @GetMapping("/users/me/posts")
    public PageResponseDTO<PostSummaryResponseDTO> getMyPosts(
            @AuthenticationPrincipal CustomOidcUser principal,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "{validation.page.min}") int page, @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "{validation.size.min}") @Max(value = 100, message = "{validation.size.max}") int size
    ) {
        return postQueryService.getUserPosts(
                principal.getMemberId(),
                page,
                size
        );
    }

    // 프로필 공개 회원의 작성 게시글 목록 조회
    @GetMapping("/profiles/{userId}/posts")
    public PageResponseDTO<PostSummaryResponseDTO> getPublicUserPosts(
            @PathVariable(name = "userId") @Positive Long memberId,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "{validation.page.min}") int page,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "{validation.size.min}") @Max(value = 100, message = "{validation.size.max}") int size
    ) {
        return postQueryService.getPublicUserPosts(
                memberId,
                page,
                size
        );
    }

    // 게시글 생성
    @PostMapping("/posts")
    public ResponseEntity<PostResponseDTO> createPost(
            @AuthenticationPrincipal CustomOidcUser principal,
            @RequestBody @Valid PostCreateRequestDTO postCreateRequestDTO
    ) {
        PostResponseDTO postResponseDTO
                = postCommandService.createPost(
                        principal.getMemberId(),
                        postCreateRequestDTO
                );

        URI location = URI.create("/posts/" + postResponseDTO.postId());

        return ResponseEntity.created(location).body(postResponseDTO);
    }

    // 게시글 목록 검색 및 조회
    @GetMapping("/posts")
    public PageResponseDTO<PostSummaryResponseDTO> getPosts(
            @AuthenticationPrincipal CustomOidcUser principal,
            @ModelAttribute @Valid PostSearchRequestDTO postSearchRequestDTO,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        Long memberId = principal == null
                ? null
                : principal.getMemberId();

        return postQueryService.getPosts(
                memberId,
                postSearchRequestDTO,
                page,
                size
        );
    }
}
