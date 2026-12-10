package io.github.vectr.community.community.controller;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.community.api.category.CategoryQueryService;
import io.github.vectr.community.community.dto.category.CategoryResponseDTO;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryQueryService categoryQueryService;

    // 게시판 카테고리 목록 조회
    @GetMapping("/categories")
    public PageResponseDTO<CategoryResponseDTO> getCategories(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "{validation.page.min}") int page,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "{validation.size.min}") @Max(value = 100, message = "{validation.size.max}") int size
    ) {
        return categoryQueryService.getCategories(page, size);
    }
}