package io.github.vectr.community.community.dto.comment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CommentCreateRequestDTO(

        @NotNull(message = "{validation.comment.postId.notNull}")
        @Positive(message = "{validation.comment.postId.positive}")
        Long postId,

        @Positive(message = "{validation.comment.parentId.positive}")
        Long parentId,

        @NotBlank(message = "{validation.comment.content.notBlank}")
        @Size(max = 500, message = "{validation.comment.content.size}")
        String content

) {}
