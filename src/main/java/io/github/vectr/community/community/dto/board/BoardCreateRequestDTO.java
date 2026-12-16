package io.github.vectr.community.community.dto.board;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BoardCreateRequestDTO(

        @NotNull(message = "{validation.board.categoryId.notNull}")
        @Positive(message = "{validation.board.categoryId.positive}")
        Long categoryId,

        @NotBlank(message = "{validation.board.name.notBlank}")
        @Size(max = 20, message = "{validation.board.name.size}")
        String name,

        @Size(max = 100, message = "{validation.board.description.size}")
        String description

) {
}