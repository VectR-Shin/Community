package io.github.vectr.community.community.api.report;

import io.github.vectr.community.community.dto.report.ReportRequestDTO;
import io.github.vectr.community.community.dto.report.ReportResultDTO;

public interface PostReportCommandService {

    // 게시글 신고 생성
    ReportResultDTO createPostReport(Long memberId, ReportRequestDTO requestDTO);
}
