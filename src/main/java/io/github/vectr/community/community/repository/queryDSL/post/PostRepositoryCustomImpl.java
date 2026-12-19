package io.github.vectr.community.community.repository.queryDSL.post;

import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import io.github.vectr.community.community.dto.notice.NoticeSummaryProjection;
import io.github.vectr.community.community.dto.post.PostSummaryProjection;
import io.github.vectr.community.community.enums.PostKeywordType;
import io.github.vectr.community.community.enums.PostType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static io.github.vectr.community.community.entity.post.QPost.post;
import static io.github.vectr.community.community.entity.tag.QPostTag.postTag;

@RequiredArgsConstructor
public class PostRepositoryCustomImpl implements PostRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public Page<PostSummaryProjection> searchPosts(
            String keyword,
            PostKeywordType keywordType,
            Long boardId,
            List<Long> tagIds,
            Boolean isPopular,
            List<Long> blockedMemberIds,
            Pageable pageable
    ) {
        // 검색 시 사용할 조건들
        BooleanExpression[] conditions = {
                post.postType.eq(PostType.POST),
                post.deletedAt.isNull(),
                post.board.deletedAt.isNull(),
                keywordContains(keyword, keywordType),
                isPopularEq(isPopular),
                boardIdEq(boardId),
                authorNotBlocked(blockedMemberIds),
                containsAllTags(tagIds)
        };

        // 게시글 목록 조회
        List<PostSummaryProjection> content = queryFactory
                .select(Projections.constructor(
                        PostSummaryProjection.class,
                        post.id,
                        post.board.id,
                        post.board.name,
                        post.memberId,
                        post.title,
                        post.viewCount,
                        post.commentCount,
                        post.likeCount,
                        post.dislikeCount,
                        post.isPopular,
                        post.createdAt
                ))
                .from(post)
                .where(conditions)
                .orderBy(
                        post.createdAt.desc(),
                        post.id.desc()
                )
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        // 전체 검색 결과 개수 조회
        Long total = queryFactory
                .select(post.id.count())
                .from(post)
                .where(conditions)
                .fetchOne();

        return new PageImpl<>(
                content,
                pageable,
                total == null ? 0L : total
        );
    }

    // 게시판 공지글 목록 조회 및 검색
    @Override
    public Page<NoticeSummaryProjection> searchNotices(
            String keyword,
            PostKeywordType keywordType,
            Long boardId,
            Pageable pageable
    ) {
        BooleanExpression[] conditions = {
                post.postType.eq(PostType.NOTICE),
                post.deletedAt.isNull(),
                post.board.deletedAt.isNull(),
                keywordContains(keyword, keywordType),
                boardIdEq(boardId)
        };

        // 공지글 목록 조회
        List<NoticeSummaryProjection> content = queryFactory
                .select(Projections.constructor(
                        NoticeSummaryProjection.class,
                        post.id,
                        post.board.id,
                        post.board.name,
                        post.memberId,
                        post.title,
                        post.viewCount,
                        post.createdAt
                ))
                .from(post)
                .where(conditions)
                .orderBy(
                        post.createdAt.desc(),
                        post.id.desc()
                )
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        // 전체 공지글 수 조회
        Long total = queryFactory
                .select(post.count())
                .from(post)
                .where(conditions)
                .fetchOne();

        return new PageImpl<>(
                content,
                pageable,
                total == null ? 0L : total
        );
    }

    // 검색어 조건
    private BooleanExpression keywordContains(
            String keyword,
            PostKeywordType keywordType
    ) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }

        return switch (keywordType) {
            case TITLE ->
                    post.title.containsIgnoreCase(keyword);

            case CONTENT ->
                    post.content.containsIgnoreCase(keyword);

            case TITLE_CONTENT ->
                    post.title.containsIgnoreCase(keyword)
                            .or(post.content.containsIgnoreCase(keyword));
        };
    }

    // 인기 게시글 여부 검색 조건
    private BooleanExpression isPopularEq(Boolean isPopular) {
        return isPopular == null
                ? null
                : post.isPopular.eq(isPopular);
    }

    // 게시판 검색 조건
    private BooleanExpression boardIdEq(Long boardId) {
        return boardId == null
                ? null
                : post.board.id.eq(boardId);
    }

    // 차단한 작성자 제외 조건
    private BooleanExpression authorNotBlocked(
            List<Long> blockedMemberIds
    ) {
        if (blockedMemberIds == null ||
                blockedMemberIds.isEmpty()) {
            return null;
        }

        return post.memberId.notIn(blockedMemberIds);
    }

    // 지정된 모든 검색 가능 태그를 포함하는 게시글 검색 조건
    private BooleanExpression containsAllTags(List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return null;
        }

        return post.id.in(
                JPAExpressions
                        .select(postTag.post.id)
                        .from(postTag)
                        .where(
                                postTag.tag.id.in(tagIds),
                                postTag.deletedAt.isNull(),
                                postTag.searchable.isTrue()
                        )
                        .groupBy(postTag.post.id)
                        .having(
                                postTag.tag.id.countDistinct()
                                        .eq((long) tagIds.size())
                        )
        );
    }
}
