package io.github.vectr.community.message.repository.jpa;

import io.github.vectr.community.message.entity.Message;
import io.github.vectr.community.message.repository.queryDSL.MessageRepositoryCustom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface MessageRepository extends JpaRepository<Message, Long>, MessageRepositoryCustom {

    // 특정 수신 메시지 읽음 처리
    @Modifying
    @Query("""
    UPDATE Message m
    SET m.isRead = true
    WHERE m.id = :messageId
      AND m.receiverId = :memberId
      AND m.isRead = false
    """)
    int readMessage(Long messageId, Long memberId);

    // 전체 수신 메시지 읽음 처리
    @Modifying
    @Query("""
    UPDATE Message m
    SET m.isRead = true
    WHERE m.receiverId = :memberId
      AND m.isRead = false
    """)
    int readAllMessages(Long memberId);

    // 특정 수신 메시지 존재 여부 확인
    boolean existsByIdAndReceiverId(Long messageId, Long receiverId);
}