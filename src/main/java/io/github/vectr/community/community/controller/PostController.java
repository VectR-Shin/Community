package io.github.vectr.community.community.controller;

import io.github.vectr.community.common.cookie.ViewCookieManager;
import io.github.vectr.community.common.cookie.ViewCookieType;
import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.community.api.post.PostCommandService;
import io.github.vectr.community.community.api.post.PostQueryService;
import io.github.vectr.community.community.api.post.PostReactionCommandService;
import io.github.vectr.community.community.api.tag.PostTagVoteCommandService;
import io.github.vectr.community.community.dto.post.*;
import io.github.vectr.community.community.dto.post.postReaction.PostReactionRequestDTO;
import io.github.vectr.community.community.dto.post.postReaction.PostReactionResponseDTO;
import io.github.vectr.community.community.dto.post.postReaction.PostReactionResult;
import io.github.vectr.community.community.dto.tag.PostTagResponseDTO;
import io.github.vectr.community.community.dto.tag.TagVote.TagVoteRequestDTO;
import io.github.vectr.community.community.dto.tag.TagVote.TagVoteResult;
import io.github.vectr.community.config.security.oauth2.user.CustomOidcUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequiredArgsConstructor
public class PostController {

    private final PostQueryService postQueryService;
    private final PostCommandService postCommandService;
    private final PostReactionCommandService postReactionCommandService;
    private final PostTagVoteCommandService postTagVoteCommandService;

    private final ViewCookieManager viewCookieManager;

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

    // 게시글 상세 조회
    @GetMapping("/posts/{postId}")
    public ResponseEntity<PostResponseDTO> getPost(
            @AuthenticationPrincipal CustomOidcUser principal,
            @PathVariable @Positive Long postId,
            @CookieValue(
                    name = "post_view_uuid",
                    required = false
            ) String uuid
    ) {
        Long memberId = principal != null
                ? principal.getMemberId()
                : null;

        // UUID 쿠키 유효성 확인
        boolean newCookie = !viewCookieManager.isValidUuid(uuid);

        if (newCookie) {
            uuid = viewCookieManager.generateUuid();
        }

        // 게시글 상세 조회
        PostResponseDTO response =
                postQueryService.getPost(memberId, postId, uuid);

        // 새로운 UUID 쿠키를 생성한 경우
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

    // 게시글 수정
    @PatchMapping("/posts/{postId}")
    public PostResponseDTO updatePost(
            @AuthenticationPrincipal CustomOidcUser principal,
            @PathVariable @Positive Long postId,
            @RequestBody @Valid PostUpdateRequestDTO postUpdateRequestDTO
    ) {
        return postCommandService.updatePost(
                principal.getMemberId(),
                postId,
                postUpdateRequestDTO
        );
    }

    // 게시글 삭제
    @DeleteMapping("/posts/{postId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePost(
            @AuthenticationPrincipal CustomOidcUser principal,
            @PathVariable @Positive Long postId
    ) {
        postCommandService.deletePost(
                principal.getMemberId(),
                postId
        );
    }

    // 추천, 비추천 지정 혹은 변경
    @PutMapping("/posts/{postId}/reactions/me")
    public ResponseEntity<PostReactionResponseDTO> setReaction(
            @AuthenticationPrincipal CustomOidcUser principal,
            @PathVariable @Positive Long postId,
            @RequestBody @Valid
            PostReactionRequestDTO postReactionRequestDTO
    ) {
        PostReactionResult result =
                postReactionCommandService.setReaction(
                        principal.getMemberId(),
                        postId,
                        postReactionRequestDTO
                );

        return ResponseEntity
                .status(result.created()
                        ? HttpStatus.CREATED
                        : HttpStatus.OK)
                .body(result.response());
    }

    // 추천, 비추천 해제
    @DeleteMapping("/posts/{postId}/reactions/me")
    public PostReactionResponseDTO removeReaction(
            @AuthenticationPrincipal CustomOidcUser principal,
            @PathVariable @Positive Long postId
    ) {
        return postReactionCommandService.removeReaction(
                principal.getMemberId(),
                postId
        );
    }

    // 게시글 태그 투표 등록 및 변경
    @PutMapping("/posts/{postId}/tags/{tagId}/votes/me")
    public ResponseEntity<PostTagResponseDTO> setVote(
            @AuthenticationPrincipal CustomOidcUser principal,
            @PathVariable @Positive Long postId,
            @PathVariable @Positive Long tagId,
            @RequestBody @Valid TagVoteRequestDTO tagVoteRequestDTO
    ) {
        TagVoteResult result =
                postTagVoteCommandService.setVote(
                        principal.getMemberId(),
                        postId,
                        tagId,
                        tagVoteRequestDTO
                );

        return ResponseEntity
                .status(
                        result.created()
                                ? HttpStatus.CREATED
                                : HttpStatus.OK
                )
                .body(result.response());
    }

    // 게시글 태그 투표 해제
    @DeleteMapping("/posts/{postId}/tags/{tagId}/votes/me")
    public PostTagResponseDTO removeVote(
            @AuthenticationPrincipal CustomOidcUser principal,
            @PathVariable @Positive Long postId,
            @PathVariable @Positive Long tagId
    ) {
        return postTagVoteCommandService.removeVote(
                principal.getMemberId(),
                postId,
                tagId
        );
    }
}
