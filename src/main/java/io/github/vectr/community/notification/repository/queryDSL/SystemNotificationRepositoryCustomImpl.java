package io.github.vectr.community.notification.repository.queryDSL;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import io.github.vectr.community.notification.entity.SystemNotification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;

import java.time.Instant;
import java.util.List;

import static io.github.vectr.community.notification.entity.QSystemNotification.systemNotification;

@RequiredArgsConstructor
public class SystemNotificationRepositoryCustomImpl
        implements SystemNotificationRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    // 시스템 알림 목록 조회 및 검색
    @Override
    public Page<SystemNotification> search(
            Instant startAt,
            Instant endAt,
            List<Long> senderIds,
            Pageable pageable
    ) {
        // 검색 조건에 해당하는 발송자가 없는 경우
        if (senderIds != null && senderIds.isEmpty()) {
            return Page.empty(pageable);
        }

        // 시스템 알림 목록 조회
        List<SystemNotification> content = queryFactory
                .selectFrom(systemNotification)
                .where(
                        createdAtGoe(startAt),
                        createdAtLt(endAt),
                        senderIdIn(senderIds)
                )
                .orderBy(
                        systemNotification.createdAt.desc(),
                        systemNotification.id.desc()
                )
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        // 페이지 응답 생성
        return PageableExecutionUtils.getPage(
                content,
                pageable,
                () -> {
                    Long total = queryFactory
                            .select(systemNotification.count())
                            .from(systemNotification)
                            .where(
                                    createdAtGoe(startAt),
                                    createdAtLt(endAt),
                                    senderIdIn(senderIds)
                            )
                            .fetchOne();

                    return total == null ? 0L : total;
                }
        );
    }

    // 검색 시작 시간 조건
    private BooleanExpression createdAtGoe(Instant startAt) {
        return startAt == null
                ? null
                : systemNotification.createdAt.goe(startAt);
    }

    // 검색 종료 시간 조건
    private BooleanExpression createdAtLt(Instant endAt) {
        return endAt == null
                ? null
                : systemNotification.createdAt.lt(endAt);
    }

    // 발송자 ID 검색 조건
    private BooleanExpression senderIdIn(List<Long> senderIds) {
        return senderIds == null
                ? null
                : systemNotification.senderId.in(senderIds);
    }
}