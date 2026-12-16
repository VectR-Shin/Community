package io.github.vectr.community.community.dto.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PostCreateRequestDTO(

        @NotNull(message = "{validation.post.boardId.notNull}")
        @Positive(message = "{validation.post.boardId.positive}")
        Long boardId,

        @NotBlank(message = "{validation.post.title.notBlank}")
        @Size(max = 50, message = "{validation.post.title.size}")
        String title,

        @NotBlank(message = "{validation.post.content.notBlank}")
        @Size(max = 5000, message = "{validation.post.content.size}")
        String content,

        @NotNull(message = "{validation.post.tagIds.notNull}")
        @Size(max = 5, message = "{validation.post.tagIds.size}")
        List<
                @NotNull(message = "{validation.post.tagId.notNull}")
                @Positive(message = "{validation.post.tagId.positive}")
                        Long
                > tagIds

) {}
