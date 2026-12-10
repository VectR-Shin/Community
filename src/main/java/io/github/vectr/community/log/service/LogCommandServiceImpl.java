package io.github.vectr.community.log.service;

import io.github.vectr.community.log.api.LogCommandService;
import io.github.vectr.community.log.entity.ActionLog;
import io.github.vectr.community.log.enums.LogActionType;
import io.github.vectr.community.log.enums.LogActorRole;
import io.github.vectr.community.log.enums.LogTargetType;
import io.github.vectr.community.log.repository.ActionLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LogCommandServiceImpl implements LogCommandService {

    private final ActionLogRepository actionLogRepository;

    // 로그 생성
    @Transactional
    public void createLog(
            Long actorId,
            LogActorRole actorRole,
            Long boardId,
            Long targetId,
            LogTargetType logTargetType,
            LogActionType logActionType,
            String message) {

        ActionLog log = new ActionLog(actorId, actorRole, boardId, targetId, logTargetType, logActionType, message);

        actionLogRepository.save(log);
    }
}
