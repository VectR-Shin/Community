package io.github.vectr.community.community.service.post;

import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.community.api.post.PostReactionCommandService;
import io.github.vectr.community.community.dto.post.postReaction.PostReactionRequestDTO;
import io.github.vectr.community.community.dto.post.postReaction.PostReactionResponseDTO;
import io.github.vectr.community.community.dto.post.postReaction.PostReactionResult;
import io.github.vectr.community.community.entity.board.Board;
import io.github.vectr.community.community.entity.post.Post;
import io.github.vectr.community.community.entity.post.PostReaction;
import io.github.vectr.community.community.enums.BoardStatus;
import io.github.vectr.community.community.enums.PostType;
import io.github.vectr.community.community.enums.ReactionType;
import io.github.vectr.community.community.exception.BoardErrorCode;
import io.github.vectr.community.community.exception.BoardSuspensionErrorCode;
import io.github.vectr.community.community.exception.PostErrorCode;
import io.github.vectr.community.community.repository.jpa.board.BoardMemberSuspensionRepository;
import io.github.vectr.community.community.repository.jpa.post.PostReactionRepository;
import io.github.vectr.community.community.repository.jpa.post.PostRepository;
import io.github.vectr.community.log.api.LogCommandService;
import io.github.vectr.community.log.enums.LogActionType;
import io.github.vectr.community.log.enums.LogActorRole;
import io.github.vectr.community.log.enums.LogTargetType;
import io.github.vectr.community.member.api.dto.user.UserSummaryResponseDTO;
import io.github.vectr.community.member.api.service.suspension.SuspensionQueryService;
import io.github.vectr.community.member.api.service.user.UserQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PostReactionCommandServiceImpl implements PostReactionCommandService {

    private final PostRepository postRepository;
    private final PostReactionRepository postReactionRepository;
    private final BoardMemberSuspensionRepository boardMemberSuspensionRepository;

    private final UserQueryService userQueryService;
    private final SuspensionQueryService suspensionQueryService;
    private final LogCommandService logCommandService;

    // 게시글 추천 및 비추천 해제
    @Override
    @Transactional
    public PostReactionResponseDTO removeReaction(
            Long memberId,
            Long postId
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

        // 기존 추천 및 비추천 기록 조회 및 비관적 쓰기 락 획득
        Optional<PostReaction> existingReaction =
                postReactionRepository.findReactionForUpdate(
                        user.memberId(),
                        postId
                );

        // 기존 추천 및 비추천 기록이 존재하는 경우 해제
        if (existingReaction.isPresent()) {
            PostReaction postReaction = existingReaction.get();

            ReactionType previousReaction =
                    postReaction.getReactionType();

            // 추천 및 비추천 기록 삭제
            postReactionRepository.delete(postReaction);

            // 기존 유형의 집계 수 감소
            decrementReactionCount(post, previousReaction);

            // 활동 로그 생성
            logCommandService.createLog(
                    user.memberId(),
                    LogActorRole.USER,
                    board.getId(),
                    post.getId(),
                    LogTargetType.POST,
                    LogActionType.REMOVE_REACTION,
                    previousReaction == ReactionType.LIKE
                            ? "게시글 추천 해제"
                            : "게시글 비추천 해제"
            );
        }

        return PostReactionResponseDTO.from(post, null);
    }

    @Override
    @Transactional
    public PostReactionResult setReaction(
            Long memberId,
            Long postId,
            PostReactionRequestDTO postReactionRequestDTO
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

        ReactionType requestedReaction =
                postReactionRequestDTO.reactionType();

        // 기존 추천 및 비추천 기록 조회
        Optional<PostReaction> existingReaction =
                postReactionRepository.findReactionForUpdate(
                        user.memberId(),
                        postId
                );

        boolean created = existingReaction.isEmpty();

        LogActionType logActionType = requestedReaction == ReactionType.LIKE
                ? LogActionType.LIKE
                : LogActionType.DISLIKE;

        if (created) {
            // 최초 추천 및 비추천 등록
            PostReaction postReaction = new PostReaction(
                    user.memberId(),
                    post,
                    requestedReaction
            );

            postReactionRepository.save(postReaction);

            incrementReactionCount(post, requestedReaction);

            // 활동 로그 생성
            logCommandService.createLog(
                    user.memberId(),
                    LogActorRole.USER,
                    board.getId(),
                    post.getId(),
                    LogTargetType.POST,
                    logActionType,
                    requestedReaction == ReactionType.LIKE
                            ? "게시글 추천"
                            : "게시글 비추천"
            );

        } else {
            PostReaction postReaction = existingReaction.get();

            ReactionType previousReaction =
                    postReaction.getReactionType();

            // 기존 상태와 다른 유형인 경우 변경
            if (previousReaction != requestedReaction) {
                decrementReactionCount(post, previousReaction);
                incrementReactionCount(post, requestedReaction);

                postReaction.changeReactionType(requestedReaction);

                // 활동 로그 생성
                logCommandService.createLog(
                        user.memberId(),
                        LogActorRole.USER,
                        board.getId(),
                        post.getId(),
                        LogTargetType.POST,
                        logActionType,
                        requestedReaction == ReactionType.LIKE
                                ? "게시글 비추천에서 추천으로 변경"
                                : "게시글 추천에서 비추천으로 변경"
                );
            }
        }

        return new PostReactionResult(
                created,
                PostReactionResponseDTO.from(
                        post,
                        requestedReaction
                )
        );
    }

    // 추천 및 비추천 수 증가
    private void incrementReactionCount(
            Post post,
            ReactionType reactionType
    ) {
        switch (reactionType) {
            case LIKE -> post.incrementLikeCount();
            case DISLIKE -> post.incrementDislikeCount();
        }
    }

    // 추천 및 비추천 수 감소
    private void decrementReactionCount(
            Post post,
            ReactionType reactionType
    ) {
        switch (reactionType) {
            case LIKE -> post.decrementLikeCount();
            case DISLIKE -> post.decrementDislikeCount();
        }
    }
}