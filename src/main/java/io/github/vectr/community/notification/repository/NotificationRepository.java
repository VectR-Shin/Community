package io.github.vectr.community.notification.repository;

import io.github.vectr.community.notification.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    // 특정 사용자의 모든 수신 알림 삭제
    void deleteAllByReceiverId(Long receiverId);

    // 특정 사용자가 수신한 알림 목록 조회
    Page<Notification> findAllByReceiverId(Long receiverId, Pageable pageable);

    // 특정 사용자가 수신한 읽지 않은 알림 개수 조회
    @Query("""
            SELECT COUNT(n)
            FROM Notification as n
            WHERE n.receiverId = :receiverId
              AND n.isRead = false
    """)
    long countUnreadByReceiverId(Long receiverId);

    // 특정 사용자가 수신한 알림 조회
    Optional<Notification> findByIdAndReceiverId(Long id, Long receiverId);

    // 특정 사용자가 수신한 모든 읽지 않은 알림을 읽음 처리
    @Modifying
    @Query("""
        UPDATE Notification n
        SET n.isRead = true
        WHERE n.receiverId = :receiverId
          AND n.isRead = false
        """)
    int readAllNotifications(@Param("receiverId") Long receiverId);
}
