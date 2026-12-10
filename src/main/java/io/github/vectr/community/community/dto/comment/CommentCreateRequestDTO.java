package io.github.vectr.community.community.dto.comment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CommentCreateRequestDTO(
        @NotNull
        @Positive
        Long postId,

        @Positive
        Long parentId,

        @NotBlank
        @Size(max = 500)
        String content
) {}
