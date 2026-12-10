package io.github.vectr.community.log.entity;

import io.github.vectr.community.log.enums.LogActionType;
import io.github.vectr.community.log.enums.LogActorRole;
import io.github.vectr.community.log.enums.LogTargetType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class ActionLogTest {

    @Nested
    @DisplayName("ActionLog 생성")
    class Create {

        @Test
        @DisplayName("모든 필드가 정상적으로 초기화된다.")
        void createWithAllFields() {
            // given
            Long actorId = 1L;
            LogActorRole actorRole = LogActorRole.ADMIN;
            Long boardId = 10L;
            Long targetId = 100L;
            LogTargetType logTargetType = LogTargetType.POST;
            LogActionType logActionType = LogActionType.DELETE;
            String message = "게시글 삭제";

            // when
            ActionLog actionLog = new ActionLog(
                    actorId,
                    actorRole,
                    boardId,
                    targetId,
                    logTargetType,
                    logActionType,
                    message
            );

            // then
            assertThat(actionLog.getActorId()).isEqualTo(actorId);
            assertThat(actionLog.getActorRole()).isEqualTo(actorRole);
            assertThat(actionLog.getBoardId()).isEqualTo(boardId);
            assertThat(actionLog.getTargetId()).isEqualTo(targetId);
            assertThat(actionLog.getLogTargetType()).isEqualTo(logTargetType);
            assertThat(actionLog.getLogActionType()).isEqualTo(logActionType);
            assertThat(actionLog.getMessage()).isEqualTo(message);
        }

        @Test
        @DisplayName("전역 작업인 경우 boardId가 null이어도 생성된다.")
        void createWithNullBoardId() {
            // given
            Long actorId = 1L;
            LogActorRole actorRole = LogActorRole.ADMIN;

            // when
            ActionLog actionLog = new ActionLog(
                    actorId,
                    actorRole,
                    null,
                    100L,
                    LogTargetType.MEMBER,
                    LogActionType.SUSPEND,
                    "회원 정지"
            );

            // then
            assertThat(actionLog.getBoardId()).isNull();
        }

        @Test
        @DisplayName("대상이 없는 작업인 경우 targetId가 null이어도 생성된다.")
        void createWithNullTargetId() {
            // given
            Long actorId = 1L;
            LogActorRole actorRole = LogActorRole.ADMIN;

            // when
            ActionLog actionLog = new ActionLog(
                    actorId,
                    actorRole,
                    null,
                    null,
                    LogTargetType.SYSTEM,
                    LogActionType.UPDATE,
                    "시스템 설정 변경"
            );

            // then
            assertThat(actionLog.getTargetId()).isNull();
        }
    }

    @Nested
    @DisplayName("ActionLog 생성 실패")
    class CreateFailure {

        @Test
        @DisplayName("actorId가 null이면 예외가 발생한다.")
        void createWithNullActorId() {
            assertThatNullPointerException()
                    .isThrownBy(() -> new ActionLog(
                            null,
                            LogActorRole.ADMIN,
                            null,
                            100L,
                            LogTargetType.POST,
                            LogActionType.DELETE,
                            "게시글 삭제"
                    ));
        }

        @Test
        @DisplayName("actorRole이 null이면 예외가 발생한다.")
        void createWithNullActorRole() {
            assertThatNullPointerException()
                    .isThrownBy(() -> new ActionLog(
                            1L,
                            null,
                            null,
                            100L,
                            LogTargetType.POST,
                            LogActionType.DELETE,
                            "게시글 삭제"
                    ));
        }

        @Test
        @DisplayName("targetType이 null이면 예외가 발생한다.")
        void createWithNullTargetType() {
            assertThatNullPointerException()
                    .isThrownBy(() -> new ActionLog(
                            1L,
                            LogActorRole.ADMIN,
                            null,
                            100L,
                            null,
                            LogActionType.DELETE,
                            "게시글 삭제"
                    ));
        }

        @Test
        @DisplayName("actionType이 null이면 예외가 발생한다.")
        void createWithNullActionType() {
            assertThatNullPointerException()
                    .isThrownBy(() -> new ActionLog(
                            1L,
                            LogActorRole.ADMIN,
                            null,
                            100L,
                            LogTargetType.POST,
                            null,
                            "게시글 삭제"
                    ));
        }

        @Test
        @DisplayName("message가 null이면 예외가 발생한다.")
        void createWithNullMessage() {
            assertThatNullPointerException()
                    .isThrownBy(() -> new ActionLog(
                            1L,
                            LogActorRole.ADMIN,
                            null,
                            100L,
                            LogTargetType.POST,
                            LogActionType.DELETE,
                            null
                    ));
        }
    }
}