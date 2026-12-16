package io.github.vectr.community.community.service.report;

import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.common.util.ConstraintViolationUtils;
import io.github.vectr.community.community.api.report.CommentReportCommandService;
import io.github.vectr.community.community.dto.report.ReportRequestDTO;
import io.github.vectr.community.community.dto.report.ReportResultDTO;
import io.github.vectr.community.community.entity.comment.Comment;
import io.github.vectr.community.community.entity.report.CommentReport;
import io.github.vectr.community.community.entity.post.Post;
import io.github.vectr.community.community.entity.report.PostReport;
import io.github.vectr.community.community.exception.*;
import io.github.vectr.community.community.repository.jpa.board.BoardMemberSuspensionRepository;
import io.github.vectr.community.community.repository.jpa.board.BoardRepository;
import io.github.vectr.community.community.repository.jpa.report.CommentReportRepository;
import io.github.vectr.community.community.repository.jpa.comment.CommentRepository;
import io.github.vectr.community.community.repository.jpa.post.PostRepository;
import io.github.vectr.community.community.repository.jpa.report.PostReportRepository;
import io.github.vectr.community.log.enums.LogTargetType;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class CommentReportCommandServiceImpl implements CommentReportCommandService {

    private final BoardRepository boardRepository;
    private final BoardMemberSuspensionRepository boardMemberSuspensionRepository;
    private final CommentRepository commentRepository;
    private final CommentReportRepository commentReportRepository;
    private final PostRepository postRepository;

    // 댓글 신고 생성
    @Override
    @Transactional
    public ReportResultDTO createCommentReport(Long memberId, ReportRequestDTO requestDTO) {
        // 1. 신고 대상의 존재/삭제 여부 판단
        Comment comment = commentRepository.findByIdAndDeletedAtIsNull(requestDTO.targetId())
                .orElseThrow(() ->
                        new BusinessException(CommentErrorCode.COMMENT_NOT_FOUND)
                );

        // 1. 댓글이 속한 게시글의 존재/삭제 여부 판단
        Long postId = comment.getPost().getId();

        Post post = postRepository.findByIdAndDeletedAtIsNull(postId)
                .orElseThrow(() ->
                        new BusinessException(PostErrorCode.POST_NOT_FOUND)
                );

        // 2. 댓글이 속한 게시판의 존재/삭제 여부 판단
        Long boardId = post.getBoard().getId();

        if (!boardRepository.existsByIdAndDeletedAtIsNull(boardId)) {
            throw new BusinessException(BoardErrorCode.BOARD_NOT_FOUND);
        }

        // 3. 사용자가 댓글이 속한 게시판에서 밴을 당했는지 판단
        if (boardMemberSuspensionRepository.existsCurrentBoardSuspension(memberId, boardId, Instant.now())) {
            throw new BusinessException(BoardSuspensionErrorCode.BOARD_MEMBER_BANNED);
        }

        // 4. 사용자가 동일한 댓글에 신고를 한 이력이 있는지 확인한다.
        if (commentReportRepository.existsByMemberIdAndComment_Id(memberId, comment.getId())) {
            throw new BusinessException(ReportErrorCode.DUPLICATE_REPORT_NOT_ALLOWED);
        }

        // 5. 신고 댓글의 작성자가 본인인지 확인
        if (Objects.equals(memberId, comment.getMemberId())) {
            throw new BusinessException(ReportErrorCode.CANNOT_REPORT_OWN_RESOURCE);
        }

        // 6. 신고 생성 및 저장
        CommentReport report = new CommentReport(
                comment,
                memberId,
                requestDTO.content(),
                requestDTO.reason()
        );

        try {
            commentReportRepository.saveAndFlush(report);
        } catch (DataIntegrityViolationException e) {
            if (ConstraintViolationUtils.isConstraintViolation(
                    e, "uq_comment_report_comment_member"
            )) {
                throw new BusinessException(
                        ReportErrorCode.DUPLICATE_REPORT_NOT_ALLOWED
                );
            }

            throw e;
        }

        // 7. 신고 결과 반환
        return new ReportResultDTO(
                boardId,
                comment.getId(),
                LogTargetType.COMMENT
        );
    }
}
