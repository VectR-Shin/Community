package io.github.vectr.community.community.api.category;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.community.dto.category.CategoryResponseDTO;

public interface CategoryQueryService {

    // 게시판 카테고리 목록 조회
    PageResponseDTO<CategoryResponseDTO> getCategories(
            int page, int size
    );
}