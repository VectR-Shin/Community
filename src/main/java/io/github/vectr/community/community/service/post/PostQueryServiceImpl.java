package io.github.vectr.community.community.service.post;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.community.api.post.PostQueryService;
import io.github.vectr.community.community.api.post.PostViewCommandService;
import io.github.vectr.community.community.dto.post.PostResponseDTO;
import io.github.vectr.community.community.dto.post.PostSearchRequestDTO;
import io.github.vectr.community.community.dto.post.PostSummaryResponseDTO;
import io.github.vectr.community.community.dto.tag.PostTagResponseDTO;
import io.github.vectr.community.community.entity.post.Post;
import io.github.vectr.community.community.enums.PostKeywordType;
import io.github.vectr.community.community.enums.PostType;
import io.github.vectr.community.community.enums.ReactionType;
import io.github.vectr.community.community.exception.BoardErrorCode;
import io.github.vectr.community.community.exception.PostErrorCode;
import io.github.vectr.community.community.exception.TagErrorCode;
import io.github.vectr.community.community.repository.jpa.board.BoardRepository;
import io.github.vectr.community.community.repository.jpa.post.PostReactionRepository;
import io.github.vectr.community.community.repository.jpa.post.PostRepository;
import io.github.vectr.community.community.repository.jpa.tag.PostTagRepository;
import io.github.vectr.community.community.repository.jpa.tag.TagRepository;
import io.github.vectr.community.community.dto.post.PostSummaryProjection;
import io.github.vectr.community.member.api.dto.user.AuthorInfoDTO;
import io.github.vectr.community.member.api.dto.user.UserSummaryResponseDTO;
import io.github.vectr.community.member.api.service.block.BlockQueryService;
import io.github.vectr.community.member.api.service.profile.ProfileQueryService;
import io.github.vectr.community.member.api.service.user.UserQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostQueryServiceImpl implements PostQueryService {

    private final PostRepository postRepository;
    private final PostReactionRepository postReactionRepository;
    private final PostTagRepository postTagRepository;
    private final BoardRepository boardRepository;
    private final TagRepository tagRepository;

    private final UserQueryService userQueryService;
    private final ProfileQueryService profileQueryService;
    private final BlockQueryService blockQueryService;
    private final PostViewCommandService postViewCommandService;

    // 프로필 공개 사용자의 게시글 목록 조회
    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<PostSummaryResponseDTO> getPublicUserPosts(
            Long memberId,
            int page,
            int size
    ) {
        // 1. 프로필 공개 여부 확인
        profileQueryService.validateProfileExistsAndIsPublic(memberId);

        // 2. 사용자가 작성한 게시글 반환
        return getUserPosts(memberId, page, size);
    }

    // 사용자의 게시글 목록 조회
    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<PostSummaryResponseDTO> getUserPosts(
            Long memberId,
            int page,
            int size
    ) {
        // 1. 페이징
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("id")
                )
        );

        // 2. 유효한 사용자 정보 조회
        UserSummaryResponseDTO userSummary =
                userQueryService.getActiveUserSummaryInfo(memberId);

        // 3. 게시글 조회 (게시판, 게시글 삭제 안 된 것만)
        Page<Post> posts = postRepository.findPostsByMemberIdAndPostType(
                memberId,
                PostType.POST,
                pageable
        );

        // 4. DTO 변환
        Page<PostSummaryResponseDTO> content = posts.map(post ->
                PostSummaryResponseDTO.from(
                        post,
                        userSummary.nickname(),
                        false
                )
        );

        // 5. 페이징 응답 생성
        return PageResponseDTO.from(content);
    }

    // 게시글 상세 조회
    @Override
    @Transactional
    public PostResponseDTO getPost(Long memberId, Long postId, String uuid) {

        // 1. 게시글 조회
        Post post = postRepository
                .findByIdAndPostTypeAndDeletedAtIsNull(
                        postId,
                        PostType.POST
                )
                .orElseThrow(() ->
                        new BusinessException(
                                PostErrorCode.POST_NOT_FOUND
                        )
                );

        // 2. 게시판 유효성 확인
        if (post.getBoard().getDeletedAt() != null) {
            throw new BusinessException(
                    BoardErrorCode.BOARD_NOT_FOUND
            );
        }

        // 3. 조회수 집계
        if (postViewCommandService.countView(postId, uuid)) {

            // 조회수가 갱신된 게시글 재조회
            post = postRepository
                    .findByIdAndPostTypeAndDeletedAtIsNull(
                            postId,
                            PostType.POST
                    )
                    .orElseThrow(() ->
                            new BusinessException(
                                    PostErrorCode.POST_NOT_FOUND
                            )
                    );

            if (post.getBoard().getDeletedAt() != null) {
                throw new BusinessException(
                        BoardErrorCode.BOARD_NOT_FOUND
                );
            }
        }

        // 4. 작성자 정보 조회
        AuthorInfoDTO authorInfo = userQueryService
                .getAuthorInfo(post.getMemberId());

        // 5. 현재 사용자의 추천 및 비추천 정보 조회
        ReactionType myReaction = null;

        if (memberId != null) {
            myReaction = postReactionRepository
                    .findReactionType(memberId, postId)
                    .orElse(null);
        }

        // 6. 게시글에 적용된 태그 및 투표 정보 조회
        List<PostTagResponseDTO> tags =
                postTagRepository.findPostTagResponses(postId, memberId);

        // 7. Response DTO 생성 및 반환
        return PostResponseDTO.from(
                post,
                authorInfo.nickname(),
                authorInfo.withdrawn(),
                myReaction,
                tags
        );
    }

    // 게시글 목록 검색 및 조회
    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<PostSummaryResponseDTO> getPosts(
            Long memberId,
            PostSearchRequestDTO postSearchRequestDTO,
            int page, int size
    ) {
        String keyword = postSearchRequestDTO.keyword();
        PostKeywordType keywordType = postSearchRequestDTO.keywordType();
        Boolean isPopular = postSearchRequestDTO.isPopular();
        Long boardId = postSearchRequestDTO.boardId();
        List<Long> tagIds = postSearchRequestDTO.tagIds();

        // 검색어 전처리
        if (keyword != null) {
            keyword = keyword.strip();

            if (keyword.isEmpty()) {
                keyword = null;
            }
        }

        // 검색 대상 기본값 적용
        if (keywordType == null) {
            keywordType = PostKeywordType.TITLE_CONTENT;
        }

        // 게시판 유효성 검증
        if (boardId != null &&
                !boardRepository.existsByIdAndDeletedAtIsNull(boardId)) {
            throw new BusinessException(BoardErrorCode.BOARD_NOT_FOUND);
        }

        if (!tagIds.isEmpty()) {
            validateSearchTags(boardId, tagIds);
        }

        // 차단한 회원 ID 목록 조회
        List<Long> blockedMemberIds = memberId == null
                ? List.of()
                : blockQueryService.findBlockedMemberIds(memberId);

        // 페이지네이션 설정
        Pageable pageable = PageRequest.of(page, size);

        // 게시글 검색
        Page<PostSummaryProjection> posts = postRepository.searchPosts(
                keyword,
                keywordType,
                boardId,
                tagIds,
                isPopular,
                blockedMemberIds,
                pageable
        );

        // 작성자 ID 목록 추출
        List<Long> authorIds = posts.getContent()
                .stream()
                .map(PostSummaryProjection::authorId)
                .toList();

        // 작성자 정보 벌크 조회 및 Map 변환
        Map<Long, AuthorInfoDTO> authorInfoMap =
                userQueryService.getAuthorInfoList(authorIds)
                        .stream()
                        .collect(Collectors.toMap(
                                AuthorInfoDTO::memberId,
                                Function.identity()
                        ));

        // 게시글 응답 DTO 생성
        Page<PostSummaryResponseDTO> result = posts.map(post -> {
            AuthorInfoDTO author = authorInfoMap.get(post.authorId());

            return PostSummaryResponseDTO.from(
                    post,
                    author.nickname(),
                    author.withdrawn()
            );
        });

        return PageResponseDTO.from(result);
    }

    // 태그 검색 조건 검증
    private void validateSearchTags(
            Long boardId, List<Long> tagIds
    ) {
        // 게시판 ID 검증
        if (boardId == null) {
            throw new BusinessException(
                    PostErrorCode.BOARD_ID_REQUIRED
            );
        }

        // 태그 중복 확인
        if (new HashSet<>(tagIds).size() != tagIds.size()) {
            throw new BusinessException(
                    TagErrorCode.DUPLICATE_TAG_IDS
            );
        }

        // 태그 유효성 검증
        long validTagCount =
                tagRepository.countByBoard_IdAndIdIn(
                        boardId,
                        tagIds
                );

        if (validTagCount != tagIds.size()) {
            throw new BusinessException(
                    TagErrorCode.INVALID_TAG_IDS
            );
        }
    }
}
