package io.github.vectr.community.community.dto.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PostCreateRequestDTO(
        @NotNull
        @Positive
        Long boardId,

        @Size(max = 50)
        @NotBlank
        String title,

        @Size(max = 5000)
        @NotBlank
        String content,

        @NotNull
        @Size(max = 5)
        List<@NotNull @Positive Long> tagIds
) {}
