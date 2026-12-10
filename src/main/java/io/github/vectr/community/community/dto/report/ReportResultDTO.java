package io.github.vectr.community.community.dto.report;

import io.github.vectr.community.log.enums.LogTargetType;

public record ReportResultDTO(
        Long boardId,
        Long targetId,
        LogTargetType logTargetType
) {
}