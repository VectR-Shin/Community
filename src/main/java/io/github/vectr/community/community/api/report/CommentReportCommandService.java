package io.github.vectr.community.community.api.report;

import io.github.vectr.community.community.dto.report.ReportRequestDTO;
import io.github.vectr.community.community.dto.report.ReportResultDTO;

public interface CommentReportCommandService {

    // 댓글 신고 생성
    ReportResultDTO createCommentReport(Long memberId, ReportRequestDTO requestDTO);
}
