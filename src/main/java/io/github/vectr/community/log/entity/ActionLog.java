package io.github.vectr.community.log.entity;

import io.github.vectr.community.common.entity.BaseCreatedAtEntity;
import io.github.vectr.community.log.enums.LogActionType;
import io.github.vectr.community.log.enums.LogActorRole;
import io.github.vectr.community.log.enums.LogTargetType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "action_log")
public class ActionLog extends BaseCreatedAtEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "actor_id", nullable = false)
    private Long actorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "actor_role", nullable = false, length = 20)
    private LogActorRole actorRole;

    @Column(name = "board_id")
    private Long boardId;

    @Column(name = "target_id")
    private Long targetId;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false, length = 30)
    private LogTargetType logTargetType;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false, length = 30)
    private LogActionType logActionType;

    @Column(nullable = false, length = 100)
    private String message;

    public ActionLog(
            Long actorId,
            LogActorRole actorRole,
            Long boardId,
            Long targetId,
            LogTargetType logTargetType,
            LogActionType logActionType,
            String message
    ) {
        this.actorId = Objects.requireNonNull(actorId);
        this.actorRole = Objects.requireNonNull(actorRole);
        this.boardId = boardId;
        this.targetId = targetId;
        this.logTargetType = Objects.requireNonNull(logTargetType);
        this.logActionType = Objects.requireNonNull(logActionType);
        this.message = Objects.requireNonNull(message);
    }
}