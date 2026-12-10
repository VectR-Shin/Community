package io.github.vectr.community.log.service;

import io.github.vectr.community.log.entity.ActionLog;
import io.github.vectr.community.log.enums.LogActionType;
import io.github.vectr.community.log.enums.LogActorRole;
import io.github.vectr.community.log.enums.LogTargetType;
import io.github.vectr.community.log.repository.ActionLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class LogCommandServiceImplTest {

    @Mock
    private ActionLogRepository actionLogRepository;

    @InjectMocks
    private LogCommandServiceImpl logCommandService;

    // 로그 생성 및 저장
    @Test
    void createLog() {
        // given
        Long actorId = 1L;
        LogActorRole actorRole = LogActorRole.USER;
        Long boardId = 10L;
        Long targetId = 100L;
        LogTargetType logTargetType = LogTargetType.POST;
        LogActionType logActionType = LogActionType.DELETE;
        String message = "게시글 삭제";

        // when
        logCommandService.createLog(
                actorId,
                actorRole,
                boardId,
                targetId,
                logTargetType,
                logActionType,
                message
        );

        // then
        ArgumentCaptor<ActionLog> captor = ArgumentCaptor.forClass(ActionLog.class);

        verify(actionLogRepository).save(captor.capture());

        ActionLog savedLog = captor.getValue();

        assertThat(savedLog.getActorId()).isEqualTo(actorId);
        assertThat(savedLog.getActorRole()).isEqualTo(actorRole);
        assertThat(savedLog.getBoardId()).isEqualTo(boardId);
        assertThat(savedLog.getTargetId()).isEqualTo(targetId);
        assertThat(savedLog.getLogTargetType()).isEqualTo(logTargetType);
        assertThat(savedLog.getLogActionType()).isEqualTo(logActionType);
        assertThat(savedLog.getMessage()).isEqualTo(message);
    }
}