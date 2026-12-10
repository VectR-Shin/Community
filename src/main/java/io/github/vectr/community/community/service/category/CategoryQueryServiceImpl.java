package io.github.vectr.community.community.service.category;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.community.api.category.CategoryQueryService;
import io.github.vectr.community.community.dto.category.CategoryResponseDTO;
import io.github.vectr.community.community.entity.board.BoardCategory;
import io.github.vectr.community.community.repository.jpa.category.BoardCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryQueryServiceImpl implements CategoryQueryService {

    private final BoardCategoryRepository boardCategoryRepository;

    // 게시판 카테고리 목록 조회
    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<CategoryResponseDTO> getCategories(
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "name")
        );

        Page<BoardCategory> categories =
                boardCategoryRepository.findAll(pageable);

        Page<CategoryResponseDTO> content =
                categories.map(CategoryResponseDTO::from);

        return PageResponseDTO.from(content);
    }
}