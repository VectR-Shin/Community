package io.github.vectr.community.community.service.comment;

import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.common.exception.CommonErrorCode;
import io.github.vectr.community.community.api.comment.CommentCommandService;
import io.github.vectr.community.community.dto.comment.CommentCreateRequestDTO;
import io.github.vectr.community.community.dto.comment.CommentResponseDTO;
import io.github.vectr.community.community.entity.board.Board;
import io.github.vectr.community.community.entity.comment.Comment;
import io.github.vectr.community.community.entity.post.Post;
import io.github.vectr.community.community.enums.BoardStatus;
import io.github.vectr.community.community.enums.PostType;
import io.github.vectr.community.community.exception.BoardErrorCode;
import io.github.vectr.community.community.exception.BoardSuspensionErrorCode;
import io.github.vectr.community.community.exception.CommentErrorCode;
import io.github.vectr.community.community.exception.PostErrorCode;
import io.github.vectr.community.community.repository.jpa.board.BoardMemberSuspensionRepository;
import io.github.vectr.community.community.repository.jpa.board.BoardRepository;
import io.github.vectr.community.community.repository.jpa.comment.CommentRepository;
import io.github.vectr.community.community.repository.jpa.post.PostRepository;
import io.github.vectr.community.log.api.LogCommandService;
import io.github.vectr.community.log.enums.LogActionType;
import io.github.vectr.community.log.enums.LogActorRole;
import io.github.vectr.community.log.enums.LogTargetType;
import io.github.vectr.community.member.api.dto.user.UserSummaryResponseDTO;
import io.github.vectr.community.member.api.service.block.BlockQueryService;
import io.github.vectr.community.member.api.service.suspension.SuspensionQueryService;
import io.github.vectr.community.member.api.service.user.UserQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class CommentCommandServiceImpl implements CommentCommandService {

    private final BoardRepository boardRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final BoardMemberSuspensionRepository boardMemberSuspensionRepository;

    private final UserQueryService userQueryService;
    private final BlockQueryService blockQueryService;
    private final SuspensionQueryService suspensionQueryService;
    private final LogCommandService logCommandService;


    // 댓글,대댓글 생성
    @Override
    @Transactional
    public CommentResponseDTO createComment(
            Long memberId,
            CommentCreateRequestDTO commentCreateRequestDTO
    ) {

        // 1. 유효한 회원 조회
        UserSummaryResponseDTO userSummary
                = userQueryService.getActiveUserSummaryInfo(memberId);

        // 2. 사용자 전역 정지 검사
        suspensionQueryService.validateNotBanned(userSummary.memberId());

        // 3. 댓글이 속할 게시글 유효성 검사
        Post post = postRepository.findByIdAndPostTypeAndDeletedAtIsNull(
                commentCreateRequestDTO.postId(),
                PostType.POST
        ).orElseThrow(() ->
                new BusinessException(PostErrorCode.POST_NOT_FOUND)
        );

        // 4. 댓글이 속할 게시판 유효성 검사
        Board board = boardRepository.findByIdAndDeletedAtIsNull(post.getBoard().getId())
                .orElseThrow(() -> new BusinessException(BoardErrorCode.BOARD_NOT_FOUND));

        // 5. 댓글이 속할 게시판 상태 검사
        if (board.getBoardStatus() != BoardStatus.NORMAL) {
            throw new BusinessException(BoardErrorCode.BOARD_READ_ONLY);
        }

        // 6. 사용자 게시판 정지 검사
        if (boardMemberSuspensionRepository
                .existsCurrentBoardSuspension(
                        userSummary.memberId(),
                        board.getId(),
                        Instant.now())
        ) {
            throw new BusinessException(BoardSuspensionErrorCode.BOARD_MEMBER_BANNED);
        }


        // 7. 2단계 이상의 댓글인지 확인
        Comment parentComment = null;

        if (commentCreateRequestDTO.parentId() != null) {
            // 8. 대댓글인 경우
            Long parentId = commentCreateRequestDTO.parentId();

            // 8-1. 유효한 최상위 댓글 조회
            parentComment = commentRepository
                    .findByIdAndPostIdAndDeletedAtIsNullAndParentIsNull(parentId, post.getId())
                    .orElseThrow(() ->
                            new BusinessException(CommentErrorCode.COMMENT_NOT_FOUND)
                    );

            // 8-2. 최상위 댓글 작성자 차단 여부 확인
            blockQueryService.validateBlockExists(userSummary.memberId(), parentComment.getMemberId());
        }

        // 9. 댓글 생성 및 저장
        Comment comment = new Comment(
                userSummary.memberId(),
                post,
                parentComment,
                commentCreateRequestDTO.content()
        );

        comment = commentRepository.save(comment);

        // 10. 게시글 댓글 수 증가
        if (postRepository.incrementCommentCount(post.getId()) == 0) {
            throw new BusinessException(CommonErrorCode.INTERNAL_SERVER_ERROR);
        }

        // 11. 댓글의 대댓글 수 증가
        if (parentComment != null) {
            if (commentRepository.incrementReplyCount(parentComment.getId()) == 0) {
                throw new BusinessException(CommonErrorCode.INTERNAL_SERVER_ERROR);
            }
        }

        // 12. 로그 생성
        logCommandService.createLog(
                userSummary.memberId(),
                LogActorRole.USER,
                board.getId(),
                comment.getId(),
                LogTargetType.COMMENT,
                LogActionType.CREATE,
                parentComment == null ? "댓글 생성" : "대댓글 생성"
        );

        // 13. CommentResponseDTO 생성 및 반환
        return CommentResponseDTO.from(
                comment,
                userSummary.nickname(),
                false, // authorWithdrawn
                false, // authorBlocked
                null   // myReaction
        );
    }
}
