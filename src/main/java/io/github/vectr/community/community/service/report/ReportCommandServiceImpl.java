package io.github.vectr.community.community.service.report;

import io.github.vectr.community.community.api.report.CommentReportCommandService;
import io.github.vectr.community.community.api.report.PostReportCommandService;
import io.github.vectr.community.community.api.report.ReportCommandService;
import io.github.vectr.community.community.dto.report.ReportRequestDTO;
import io.github.vectr.community.community.dto.report.ReportResultDTO;
import io.github.vectr.community.log.api.LogCommandService;
import io.github.vectr.community.log.enums.LogActionType;
import io.github.vectr.community.log.enums.LogActorRole;
import io.github.vectr.community.member.api.service.suspension.SuspensionQueryService;
import io.github.vectr.community.member.api.service.user.UserQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReportCommandServiceImpl implements ReportCommandService {

    private final UserQueryService userQueryService;
    private final SuspensionQueryService suspensionQueryService;
    private final CommentReportCommandService commentReportCommandService;
    private final PostReportCommandService postReportCommandService;
    private final LogCommandService logCommandService;

    // 리소스 신고 생성
    @Override
    @Transactional
    public void createReport(Long memberId, ReportRequestDTO requestDTO) {
        // 1. 회원 유효 검사
        userQueryService.validateUser(memberId);

        // 2. 사용자 전역 밴 여부 확인
        suspensionQueryService.validateNotBanned(memberId);

        // 3. 신고 생성
        ReportResultDTO result = switch (requestDTO.targetType()) {
            case POST ->// 3.1. 게시글 신고
                    postReportCommandService.createPostReport(memberId, requestDTO);
            case COMMENT ->// 3.2. 댓글 신고
                    commentReportCommandService.createCommentReport(memberId, requestDTO);
        };

        // 4. 신고 로그 생성
        String message = switch(result.logTargetType()) {
            case POST -> "게시글 신고";
            case COMMENT -> "댓글 신고";
            default -> throw new IllegalStateException("지원하지 않는 신고 대상 유형입니다: " + result.logTargetType());
        };

        logCommandService.createLog(
                memberId,
                LogActorRole.USER,
                result.boardId(),
                result.targetId(),
                result.logTargetType(),
                LogActionType.CREATE,
                message
        );
    }
}
