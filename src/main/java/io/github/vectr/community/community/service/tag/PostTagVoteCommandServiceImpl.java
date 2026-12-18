package io.github.vectr.community.community.service.tag;

import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.community.api.tag.PostTagVoteCommandService;
import io.github.vectr.community.community.dto.tag.PostTagResponseDTO;
import io.github.vectr.community.community.dto.tag.TagVote.TagVoteRequestDTO;
import io.github.vectr.community.community.dto.tag.TagVote.TagVoteResult;
import io.github.vectr.community.community.entity.board.Board;
import io.github.vectr.community.community.entity.post.Post;
import io.github.vectr.community.community.entity.tag.PostTag;
import io.github.vectr.community.community.entity.tag.PostTagVote;
import io.github.vectr.community.community.enums.BoardStatus;
import io.github.vectr.community.community.enums.PostType;
import io.github.vectr.community.community.enums.TagVoteType;
import io.github.vectr.community.community.exception.BoardErrorCode;
import io.github.vectr.community.community.exception.BoardSuspensionErrorCode;
import io.github.vectr.community.community.exception.PostErrorCode;
import io.github.vectr.community.community.exception.TagErrorCode;
import io.github.vectr.community.community.repository.jpa.board.BoardMemberSuspensionRepository;
import io.github.vectr.community.community.repository.jpa.post.PostRepository;
import io.github.vectr.community.community.repository.jpa.tag.PostTagRepository;
import io.github.vectr.community.community.repository.jpa.tag.PostTagVoteRepository;
import io.github.vectr.community.community.repository.jpa.tag.TagRepository;
import io.github.vectr.community.log.api.LogCommandService;
import io.github.vectr.community.log.enums.LogActionType;
import io.github.vectr.community.log.enums.LogActorRole;
import io.github.vectr.community.log.enums.LogTargetType;
import io.github.vectr.community.member.api.service.suspension.SuspensionQueryService;
import io.github.vectr.community.member.api.service.user.UserQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PostTagVoteCommandServiceImpl implements PostTagVoteCommandService {

    private final PostRepository postRepository;
    private final TagRepository tagRepository;
    private final PostTagRepository postTagRepository;
    private final PostTagVoteRepository postTagVoteRepository;
    private final BoardMemberSuspensionRepository boardMemberSuspensionRepository;

    private final UserQueryService userQueryService;
    private final SuspensionQueryService suspensionQueryService;
    private final LogCommandService logCommandService;

    @Value("${community.tag.score.relevant-weight}")
    private long relevantWeight;

    @Value("${community.tag.score.irrelevant-weight}")
    private long irrelevantWeight;

    @Value("${community.tag.score.searchable-threshold}")
    private long searchableThreshold;

    // 게시글 태그 투표 등록 및 변경
    @Override
    @Transactional
    public TagVoteResult setVote(
            Long memberId,
            Long postId,
            Long tagId,
            TagVoteRequestDTO tagVoteRequestDTO
    ) {

        // 1. 회원 유효성 검증
        userQueryService.validateUser(memberId);

        // 2. 전역 활동 정지 여부 확인
        suspensionQueryService.validateNotBanned(memberId);

        // 3. 유효한 게시글 조회 및 비관적 쓰기 락 획득
        Post post = postRepository
                .findByIdForUpdate(postId, PostType.POST)
                .orElseThrow(() ->
                        new BusinessException(
                                PostErrorCode.POST_NOT_FOUND
                        )
                );

        Board board = post.getBoard();

        // 4. 게시판 유효성 확인
        if (board.getDeletedAt() != null) {
            throw new BusinessException(
                    BoardErrorCode.BOARD_NOT_FOUND
            );
        }

        // 5. 게시판 상태 확인
        if (board.getBoardStatus() != BoardStatus.NORMAL) {
            throw new BusinessException(
                    BoardErrorCode.BOARD_READ_ONLY
            );
        }

        // 6. 게시판 활동 정지 여부 확인
        if (boardMemberSuspensionRepository
                .existsCurrentBoardSuspension(
                        memberId,
                        board.getId(),
                        Instant.now()
                )
        ) {
            throw new BusinessException(
                    BoardSuspensionErrorCode.BOARD_MEMBER_BANNED
            );
        }

        // 7. 태그 유효성 확인 및 비관적 읽기 락 획득
        tagRepository
                .findByIdAndBoardIdForShare(
                        tagId,
                        board.getId()
                )
                .orElseThrow(() ->
                        new BusinessException(
                                TagErrorCode.TAG_NOT_FOUND
                        )
                );

        // 8. 게시글 태그 관계 조회 및 비관적 쓰기 락 획득
        PostTag postTag = postTagRepository
                .findByPostIdAndTagIdForUpdate(
                        postId,
                        tagId
                )
                .orElseThrow(() ->
                        new BusinessException(
                                TagErrorCode.POST_TAG_NOT_FOUND
                        )
                );

        // 9. 기존 투표 기록 조회 및 비관적 쓰기 락 획득
        Optional<PostTagVote> existingVote =
                postTagVoteRepository.findVoteForUpdate(
                        memberId,
                        postTag.getId()
                );

        TagVoteType requestedVoteType =
                tagVoteRequestDTO.voteType();

        boolean created = existingVote.isEmpty();
        boolean updated = false;

        // 10. 최초 투표 등록
        if (created) {

            PostTagVote postTagVote = new PostTagVote(
                    memberId,
                    postTag,
                    requestedVoteType
            );

            postTagVoteRepository.save(postTagVote);

            incrementVoteCount(postTag, requestedVoteType);

            updated = true;

        } else {

            PostTagVote postTagVote = existingVote.get();

            TagVoteType previousVoteType =
                    postTagVote.getTagVoteType();

            // 11. 기존 투표 유형 변경
            if (previousVoteType != requestedVoteType) {

                decrementVoteCount(postTag, previousVoteType);

                incrementVoteCount(postTag, requestedVoteType);

                postTagVote.changeVoteType(requestedVoteType);

                updated = true;
            }
        }

        // 12. 실제 투표 변경 사항이 있는 경우
        if (updated) {

            // 검색 노출 여부 갱신
            refreshSearchable(postTag);

            // 로그 생성
            logCommandService.createLog(
                    memberId,
                    LogActorRole.USER,
                    board.getId(),
                    postTag.getId(),
                    LogTargetType.POST_TAG,
                    requestedVoteType == TagVoteType.RELEVANT
                            ? LogActionType.RELEVANT
                            : LogActionType.IRRELEVANT,
                    getVoteLogMessage(
                            requestedVoteType,
                            created
                    )
            );
        }

        // 13. 응답 생성 및 반환
        return new TagVoteResult(
                created,
                PostTagResponseDTO.from(
                        postTag,
                        requestedVoteType
                )
        );
    }

    // 게시글 태그 투표 해제
    @Override
    @Transactional
    public PostTagResponseDTO removeVote(
            Long memberId,
            Long postId,
            Long tagId
    ) {
        // 1. 회원 유효성 확인
        userQueryService.validateUser(memberId);

        // 2. 전역 활동 정지 여부 확인
        suspensionQueryService.validateNotBanned(memberId);

        // 3. 게시글 조회 (X Lock)
        Post post = postRepository
                .findByIdForUpdate(postId, PostType.POST)
                .orElseThrow(() ->
                        new BusinessException(PostErrorCode.POST_NOT_FOUND)
                );

        // 4. 게시판 유효성 확인
        Board board = post.getBoard();

        if (board.getDeletedAt() != null) {
            throw new BusinessException(BoardErrorCode.BOARD_NOT_FOUND);
        }

        // 5. 게시판 상태 확인
        if (board.getBoardStatus() != BoardStatus.NORMAL) {
            throw new BusinessException(BoardErrorCode.BOARD_READ_ONLY);
        }

        // 6. 게시판 활동 정지 여부 확인
        if (boardMemberSuspensionRepository.existsCurrentBoardSuspension(
                memberId, board.getId(), Instant.now()
        )) {
            throw new BusinessException(
                    BoardSuspensionErrorCode.BOARD_MEMBER_BANNED
            );
        }

        // 7. 게시판 태그 조회 (S Lock)
        tagRepository.findByIdAndBoardIdForShare(tagId, board.getId())
                .orElseThrow(() ->
                        new BusinessException(TagErrorCode.TAG_NOT_FOUND)
                );

        // 8. 게시글 태그 관계 조회 (X Lock)
        PostTag postTag = postTagRepository
                .findByPostIdAndTagIdForUpdate(postId, tagId)
                .orElseThrow(() ->
                        new BusinessException(TagErrorCode.POST_TAG_NOT_FOUND)
                );

        // 9. 기존 투표 기록 조회 (X Lock)
        Optional<PostTagVote> existingVote =
                postTagVoteRepository.findVoteForUpdate(
                        memberId,
                        postTag.getId()
                );

        // 10. 기존 투표 해제
        if (existingVote.isPresent()) {
            PostTagVote postTagVote = existingVote.get();
            TagVoteType previousVoteType = postTagVote.getTagVoteType();

            // 투표 기록 삭제
            postTagVoteRepository.delete(postTagVote);

            // 기존 투표 수 감소
            decrementVoteCount(postTag, previousVoteType);

            // 검색 노출 여부 갱신
            refreshSearchable(postTag);

            // 관리 로그 생성
            logCommandService.createLog(
                    memberId,
                    LogActorRole.USER,
                    board.getId(),
                    postTag.getId(),
                    LogTargetType.POST_TAG,
                    LogActionType.REMOVE_VOTE,
                    getRemoveVoteLogMessage(previousVoteType)
            );
        }

        // 11. Response DTO 생성 및 반환
        return PostTagResponseDTO.from(postTag, null);
    }

    // 태그 투표 수 증가
    private void incrementVoteCount(
            PostTag postTag,
            TagVoteType voteType
    ) {
        switch (voteType) {
            case RELEVANT ->
                    postTag.incrementRelevantCount();

            case IRRELEVANT ->
                    postTag.incrementIrrelevantCount();
        }
    }

    // 태그 투표 수 감소
    private void decrementVoteCount(
            PostTag postTag,
            TagVoteType voteType
    ) {
        switch (voteType) {
            case RELEVANT ->
                    postTag.decrementRelevantCount();

            case IRRELEVANT ->
                    postTag.decrementIrrelevantCount();
        }
    }

    // 태그 검색 노출 여부 갱신
    private void refreshSearchable(PostTag postTag) {

        long score =
                postTag.getRelevantCount() * relevantWeight
                        + postTag.getIrrelevantCount() * irrelevantWeight;

        postTag.changeSearchable(
                score >= searchableThreshold
        );
    }

    // 태그 투표 로그 메시지 생성
    private String getVoteLogMessage(
            TagVoteType voteType,
            boolean created
    ) {
        if (created) {
            return switch (voteType) {
                case RELEVANT ->
                        "게시글 태그 관련 있음 투표";

                case IRRELEVANT ->
                        "게시글 태그 관련 없음 투표";
            };
        }

        return switch (voteType) {
            case RELEVANT ->
                    "게시글 태그 관련 없음에서 관련 있음으로 변경";

            case IRRELEVANT ->
                    "게시글 태그 관련 있음에서 관련 없음으로 변경";
        };
    }

    private String getRemoveVoteLogMessage(TagVoteType voteType) {
        return switch (voteType) {
            case RELEVANT -> "게시글 태그 관련 있음 투표 해제";
            case IRRELEVANT -> "게시글 태그 관련 없음 투표 해제";
        };
    }
}