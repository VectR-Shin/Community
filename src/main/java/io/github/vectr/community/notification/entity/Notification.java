package io.github.vectr.community.notification.entity;

import io.github.vectr.community.common.entity.BaseCreatedAtEntity;
import io.github.vectr.community.notification.enums.NotificationActionType;
import io.github.vectr.community.notification.enums.NotificationTargetType;
import jakarta.persistence.*;
import lombok.*;

import java.util.Objects;

@Entity
@Table(name = "notification")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Notification extends BaseCreatedAtEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "receiver_id", nullable = false)
    private Long receiverId;

    @Column(name = "board_id")
    private Long boardId;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false, length = 30)
    private NotificationActionType notificationActionType;

    @Column(nullable = false, length = 200)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false, length = 30)
    private NotificationTargetType notificationTargetType;

    @Column(name = "target_id")
    private Long targetId;

    @Column(name = "is_read", nullable = false)
    private boolean isRead;

    public Notification(
            Long receiverId,
            Long boardId,
            NotificationActionType notificationActionType,
            String content,
            NotificationTargetType notificationTargetType,
            Long targetId,
            boolean isRead
    ) {
        this.receiverId = Objects.requireNonNull(receiverId);
        this.boardId = boardId;
        this.notificationActionType = Objects.requireNonNull(notificationActionType);
        this.content = Objects.requireNonNull(content);
        this.notificationTargetType = Objects.requireNonNull(notificationTargetType);
        this.targetId = targetId;
        this.isRead = isRead;
    }

    public void readNotification() {
        this.isRead = true;
    }
}