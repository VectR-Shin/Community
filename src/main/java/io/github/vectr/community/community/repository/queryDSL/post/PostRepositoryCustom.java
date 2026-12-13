package io.github.vectr.community.community.repository.queryDSL.post;

import io.github.vectr.community.community.dto.post.PostSummaryProjection;
import io.github.vectr.community.community.enums.PostKeywordType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PostRepositoryCustom {

    // 게시글 목록 검색 및 조회
    Page<PostSummaryProjection> searchPosts(
            String keyword,
            PostKeywordType keywordType,
            Long boardId,
            List<Long> tagIds,
            Boolean isPopular,
            List<Long> blockedMemberIds,
            Pageable pageable
    );
}