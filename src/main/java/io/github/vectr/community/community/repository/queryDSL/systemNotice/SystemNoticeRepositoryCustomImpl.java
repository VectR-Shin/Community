package io.github.vectr.community.community.repository.queryDSL.systemNotice;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import io.github.vectr.community.community.entity.systemNotice.SystemNotice;
import io.github.vectr.community.community.enums.SystemNoticeKeywordType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;

import java.util.List;

import static io.github.vectr.community.community.entity.systemNotice.QSystemNotice.systemNotice;

@RequiredArgsConstructor
public class SystemNoticeRepositoryCustomImpl
        implements SystemNoticeRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    // 전체 공지글 검색 및 조회
    @Override
    public Page<SystemNotice> searchSystemNotices(
            String keyword,
            SystemNoticeKeywordType keywordType,
            Pageable pageable
    ) {
        BooleanExpression keywordCondition =
                containsKeyword(keyword, keywordType);

        // 전체 공지글 목록 조회
        List<SystemNotice> content = queryFactory
                .selectFrom(systemNotice)
                .where(
                        systemNotice.deletedAt.isNull(),
                        keywordCondition
                )
                .orderBy(
                        systemNotice.createdAt.desc(),
                        systemNotice.id.desc()
                )
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        // 페이지 객체 생성
        return PageableExecutionUtils.getPage(
                content,
                pageable,
                () -> {
                    Long total = queryFactory
                            .select(systemNotice.count())
                            .from(systemNotice)
                            .where(
                                    systemNotice.deletedAt.isNull(),
                                    keywordCondition
                            )
                            .fetchOne();

                    return total == null ? 0L : total;
                }
        );
    }

    // 검색어 유형에 따른 검색 조건 생성
    private BooleanExpression containsKeyword(
            String keyword,
            SystemNoticeKeywordType keywordType
    ) {
        if (keyword == null) {
            return null;
        }

        return switch (keywordType) {
            case TITLE ->
                    systemNotice.title.containsIgnoreCase(keyword);

            case CONTENT ->
                    systemNotice.content.containsIgnoreCase(keyword);
        };
    }
}