package io.github.vectr.community.community.service.post;

import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.community.api.post.PostCommandService;
import io.github.vectr.community.community.dto.post.PostCreateRequestDTO;
import io.github.vectr.community.community.dto.post.PostResponseDTO;
import io.github.vectr.community.community.dto.post.PostUpdateRequestDTO;
import io.github.vectr.community.community.dto.tag.PostTagResponseDTO;
import io.github.vectr.community.community.entity.board.Board;
import io.github.vectr.community.community.entity.post.Post;
import io.github.vectr.community.community.entity.tag.PostTag;
import io.github.vectr.community.community.entity.tag.Tag;
import io.github.vectr.community.community.enums.BoardStatus;
import io.github.vectr.community.community.enums.PostType;
import io.github.vectr.community.community.enums.ReactionType;
import io.github.vectr.community.community.exception.BoardErrorCode;
import io.github.vectr.community.community.exception.BoardSuspensionErrorCode;
import io.github.vectr.community.community.exception.PostErrorCode;
import io.github.vectr.community.community.exception.TagErrorCode;
import io.github.vectr.community.community.repository.jpa.board.BoardMemberSuspensionRepository;
import io.github.vectr.community.community.repository.jpa.board.BoardRepository;
import io.github.vectr.community.community.repository.jpa.post.PostReactionRepository;
import io.github.vectr.community.community.repository.jpa.post.PostRepository;
import io.github.vectr.community.community.repository.jpa.tag.PostTagRepository;
import io.github.vectr.community.community.repository.jpa.tag.TagRepository;
import io.github.vectr.community.log.api.LogCommandService;
import io.github.vectr.community.log.enums.LogActionType;
import io.github.vectr.community.log.enums.LogActorRole;
import io.github.vectr.community.log.enums.LogTargetType;
import io.github.vectr.community.member.api.dto.user.UserSummaryResponseDTO;
import io.github.vectr.community.member.api.service.suspension.SuspensionQueryService;
import io.github.vectr.community.member.api.service.user.UserQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostCommandServiceImpl implements PostCommandService {

    private final BoardRepository boardRepository;
    private final BoardMemberSuspensionRepository boardMemberSuspensionRepository;
    private final TagRepository tagRepository;
    private final PostRepository postRepository;
    private final PostTagRepository postTagRepository;
    private final PostReactionRepository postReactionRepository;

    private final UserQueryService userQueryService;
    private final SuspensionQueryService suspensionQueryService;
    private final LogCommandService logCommandService;

    // 게시글 생성
    @Override
    @Transactional
    public PostResponseDTO createPost(
            Long memberId,
            PostCreateRequestDTO postCreateRequestDTO
    ) {

        // 1. 유효한 사용자 정보 조회
        UserSummaryResponseDTO validUserSummaryInfo
                = userQueryService.getActiveUserSummaryInfo(memberId);

        // 2. 전역 정지 여부 확인
        suspensionQueryService.validateNotBanned(validUserSummaryInfo.memberId());

        // 3. 유효한 게시판 정보 조회
        Board board
                = boardRepository.findByIdAndDeletedAtIsNull(postCreateRequestDTO.boardId())
                .orElseThrow(() ->
                        new BusinessException(BoardErrorCode.BOARD_NOT_FOUND)
                );

        // 4. 게시판 상태 확인
        if (board.getBoardStatus() != BoardStatus.NORMAL) {
            throw new BusinessException(BoardErrorCode.BOARD_READ_ONLY);
        }

        // 5. 게시판 정지 여부 확인
        if (boardMemberSuspensionRepository
                .existsCurrentBoardSuspension(
                        validUserSummaryInfo.memberId(),
                        board.getId(),
                        Instant.now())
        ) {
            throw new BusinessException(BoardSuspensionErrorCode.BOARD_MEMBER_BANNED);
        }

        // 6. 태그 검증
        List<Tag> tags = validateTags(
                board.getId(),
                postCreateRequestDTO.tagIds()
        );

        // 7. 게시글 생성 및 저장
        Post post = new Post(
                validUserSummaryInfo.memberId(),
                board,
                postCreateRequestDTO.title(),
                postCreateRequestDTO.content(),
                PostType.POST
        );

        Post savedPost = postRepository.save(post);

        // 8. 게시글-태그 관계 생성 및 저장
        List<PostTag> postTags
                = tags
                .stream()
                .map(tag -> new PostTag(savedPost, tag))
                .toList();

        postTagRepository.saveAll(postTags);

        // 9. 로그 생성
        logCommandService.createLog(
                validUserSummaryInfo.memberId(),
                LogActorRole.USER,
                board.getId(),
                savedPost.getId(),
                LogTargetType.POST,
                LogActionType.CREATE,
                "게시글 생성"
        );

        // 10. PostResponseDTO 생성 및 반환
        List<PostTagResponseDTO> tagResponses = postTags.stream()
                .map(postTag -> PostTagResponseDTO.from(postTag, null))
                .toList();

        return PostResponseDTO.from(
                savedPost,
                validUserSummaryInfo.nickname(),
                false, // authorWithdrawn
                null,  // myReaction
                tagResponses
        );
    }

    // 게시글 수정
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PostResponseDTO updatePost(
            Long memberId,
            Long postId,
            PostUpdateRequestDTO postUpdateRequestDTO
    ) {
        // 유효한 사용자 정보 조회
        UserSummaryResponseDTO user =
                userQueryService.getActiveUserSummaryInfo(memberId);

        // 전역 활동 정지 여부 확인
        suspensionQueryService.validateNotBanned(user.memberId());

        // 일반 게시글 조회 및 비관적 쓰기 락 획득
        Post post = postRepository
                .findByIdForUpdate(postId, PostType.POST)
                .orElseThrow(() ->
                        new BusinessException(
                                PostErrorCode.POST_NOT_FOUND
                        )
                );

        Board board = post.getBoard();

        // 게시판 유효성 확인
        if (board.getDeletedAt() != null) {
            throw new BusinessException(
                    BoardErrorCode.BOARD_NOT_FOUND
            );
        }

        // 게시판 상태 확인
        if (board.getBoardStatus() != BoardStatus.NORMAL) {
            throw new BusinessException(
                    BoardErrorCode.BOARD_READ_ONLY
            );
        }

        // 게시판 활동 정지 여부 확인
        if (boardMemberSuspensionRepository
                .existsCurrentBoardSuspension(
                        user.memberId(),
                        board.getId(),
                        Instant.now()
                )
        ) {
            throw new BusinessException(
                    BoardSuspensionErrorCode.BOARD_MEMBER_BANNED
            );
        }

        // 게시글 소유권 확인
        if (!Objects.equals(post.getMemberId(), user.memberId())) {
            throw new BusinessException(
                    PostErrorCode.POST_ACCESS_DENIED
            );
        }

        String title = postUpdateRequestDTO.title();
        String content = postUpdateRequestDTO.content();
        List<Long> tagIds = postUpdateRequestDTO.tagIds();

        boolean updated = false;

        // 게시글 제목 수정
        if (title != null && !title.equals(post.getTitle())) {
            post.changeTitle(title);
            updated = true;
        }

        // 게시글 내용 수정
        if (content != null && !content.equals(post.getContent())) {
            post.changeContent(content);
            updated = true;
        }

        // 게시글 태그 수정
        if (tagIds != null && updatePostTags(post, tagIds)) {
            post.markAsEdited();
            updated = true;
        }

        // 실제 변경 사항이 존재하는 경우 활동 로그 생성
        if (updated) {
            logCommandService.createLog(
                    user.memberId(),
                    LogActorRole.USER,
                    board.getId(),
                    post.getId(),
                    LogTargetType.POST,
                    LogActionType.UPDATE,
                    "게시글 수정"
            );
        }

        // 현재 사용자의 추천 및 비추천 상태 조회
        ReactionType myReaction = postReactionRepository
                .findReactionType(user.memberId(), postId)
                .orElse(null);

        // 현재 적용된 태그 및 투표 정보 조회
        List<PostTagResponseDTO> tags =
                postTagRepository.findPostTagResponses(
                        postId,
                        user.memberId()
                );

        return PostResponseDTO.from(
                post,
                user.nickname(),
                false,
                myReaction,
                tags
        );
    }

    // 게시글 삭제
    @Override
    @Transactional
    public void deletePost(Long memberId, Long postId) {

        // 회원 유효성 검증
        userQueryService.validateUser(memberId);

        // 전역 활동 정지 여부 검증
        suspensionQueryService.validateNotBanned(memberId);

        // 유효한 게시글 조회 및 비관적 쓰기 락 획득
        Post post = postRepository
                .findByIdForUpdate(postId, PostType.POST)
                .orElseThrow(() ->
                        new BusinessException(PostErrorCode.POST_NOT_FOUND)
                );

        // 게시판 유효성 검증
        Board board = post.getBoard();

        if (board.getDeletedAt() != null) {
            throw new BusinessException(BoardErrorCode.BOARD_NOT_FOUND);
        }

        // 게시판 상태 검증
        if (board.getBoardStatus() != BoardStatus.NORMAL) {
            throw new BusinessException(BoardErrorCode.BOARD_READ_ONLY);
        }

        // 게시판 활동 정지 여부 검증
        if (boardMemberSuspensionRepository
                .existsCurrentBoardSuspension(memberId, board.getId(), Instant.now())) {
            throw new BusinessException(
                    BoardSuspensionErrorCode.BOARD_MEMBER_BANNED
            );
        }

        // 게시글 소유권 검증
        if (!Objects.equals(post.getMemberId(), memberId)) {
            throw new BusinessException(PostErrorCode.POST_ACCESS_DENIED);
        }

        // 게시글 Soft Delete
        post.delete();

        // 로그 생성
        logCommandService.createLog(
                memberId,
                LogActorRole.USER,
                board.getId(),
                post.getId(),
                LogTargetType.POST,
                LogActionType.DELETE,
                "게시글 삭제"
        );
    }

    // 태그 검증 및 조회
    private List<Tag> validateTags(Long boardId, List<Long> tagIds) {

        // 태그가 없는 경우
        if (tagIds.isEmpty()) {
            return List.of();
        }

        // 중복 태그 확인
        if (tagIds.size() != tagIds.stream().distinct().count()) {
            throw new BusinessException(TagErrorCode.CANNOT_USE_SAME_TAG);
        }

        // 해당 게시판에 속한 태그 조회
        List<Tag> tags = tagRepository.findAllByBoard_IdAndIdIn(boardId, tagIds);

        // 존재하지 않거나 해당 게시판에 속하지 않은 태그 확인
        if (tags.size() != tagIds.size()) {
            throw new BusinessException(TagErrorCode.TAG_NOT_FOUND);
        }

        return tags;
    }

    // 게시글 태그 수정
    private boolean updatePostTags(
            Post post,
            List<Long> tagIds
    ) {
        // 요청된 태그 목록 검증
        List<Tag> tags = validateTags(
                post.getBoard().getId(),
                tagIds
        );

        // 적용 해제된 관계를 포함한 기존 태그 관계 조회
        List<PostTag> existingPostTags =
                postTagRepository.findAllByPostIdForUpdate(
                        post.getId()
                );

        // 요청된 태그 ID 집합 생성
        Set<Long> requestedTagIds = new HashSet<>(tagIds);

        // 기존 태그 관계를 태그 ID 기준으로 매핑
        Map<Long, PostTag> existingPostTagMap =
                existingPostTags.stream()
                        .collect(Collectors.toMap(
                                postTag -> postTag.getTag().getId(),
                                Function.identity()
                        ));

        boolean updated = false;

        // 요청 목록에서 제외된 기존 태그 적용 해제
        for (PostTag postTag : existingPostTags) {
            Long tagId = postTag.getTag().getId();

            if (!postTag.isDeleted()
                    && !requestedTagIds.contains(tagId)) {
                postTag.delete();
                updated = true;
            }
        }

        List<PostTag> newPostTags = new ArrayList<>();

        // 요청된 태그 적용
        for (Tag tag : tags) {
            PostTag existingPostTag =
                    existingPostTagMap.get(tag.getId());

            if (existingPostTag == null) {
                // 새로운 태그 관계 생성
                newPostTags.add(new PostTag(post, tag));
                updated = true;

            } else if (existingPostTag.isDeleted()) {
                // 기존 태그 관계 복구
                existingPostTag.restore();
                updated = true;
            }
        }

        // 새롭게 생성된 태그 관계 저장
        if (!newPostTags.isEmpty()) {
            postTagRepository.saveAll(newPostTags);
        }

        return updated;
    }
}
