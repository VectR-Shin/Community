package io.github.vectr.community.log.api;

import io.github.vectr.community.log.enums.LogActionType;
import io.github.vectr.community.log.enums.LogActorRole;
import io.github.vectr.community.log.enums.LogTargetType;

public interface LogCommandService {

    // 로그 생성
    void createLog(
            Long actorId,
            LogActorRole actorRole,
            Long boardId,
            Long targetId,
            LogTargetType logTargetType,
            LogActionType logActionType,
            String message);
}
