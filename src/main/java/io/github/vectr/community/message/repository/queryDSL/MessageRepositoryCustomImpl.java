package io.github.vectr.community.message.repository.queryDSL;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import io.github.vectr.community.message.entity.Message;
import io.github.vectr.community.message.entity.QMessage;
import io.github.vectr.community.message.enums.MessageType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class MessageRepositoryCustomImpl implements MessageRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    private final QMessage message = QMessage.message;

    // 메시지 목록 조회 및 검색
    @Override
    public Page<Message> searchMessages(
            Long memberId,
            MessageType messageType,
            Boolean isRead,
            List<Long> counterpartIds,
            Pageable pageable
    ) {
        if (counterpartIds != null && counterpartIds.isEmpty()) {
            return Page.empty(pageable);
        }

        BooleanExpression[] conditions = {
                messageTypeEq(memberId, messageType),
                isReadEq(isRead),
                counterpartIdIn(memberId, counterpartIds)
        };

        // 메시지 목록 조회
        List<Message> content = queryFactory
                .selectFrom(message)
                .where(conditions)
                .orderBy(
                        message.createdAt.desc(),
                        message.id.desc()
                )
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        // 전체 메시지 수 조회
        Long total = queryFactory
                .select(message.id.count())
                .from(message)
                .where(conditions)
                .fetchOne();

        return new PageImpl<>(
                content,
                pageable,
                total == null ? 0L : total
        );
    }

    // 메시지 전송·수신 여부 검색 조건
    private BooleanExpression messageTypeEq(
            Long memberId,
            MessageType messageType
    ) {
        if (messageType == null) {
            return message.senderId.eq(memberId)
                    .or(message.receiverId.eq(memberId));
        }

        return switch (messageType) {
            case SENT -> message.senderId.eq(memberId);
            case RECEIVED -> message.receiverId.eq(memberId);
        };
    }

    // 메시지 읽음 상태 검색 조건
    private BooleanExpression isReadEq(Boolean isRead) {
        return isRead == null
                ? null
                : message.isRead.eq(isRead);
    }

    // 메시지 상대방 검색 조건
    private BooleanExpression counterpartIdIn(
            Long memberId,
            List<Long> counterpartIds
    ) {
        if (counterpartIds == null) {
            return null;
        }

        return message.senderId.eq(memberId)
                .and(message.receiverId.in(counterpartIds))
                .or(
                        message.receiverId.eq(memberId)
                                .and(message.senderId.in(counterpartIds))
                );
    }
}