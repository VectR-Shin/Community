package io.github.vectr.community.community.dto.post;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PostUpdateRequestDTO(
        @Size(
                max = 50,
                message = "{validation.post.title.size}"
        )
        @Pattern(
                regexp = "(?s).*\\S.*",
                message = "{validation.post.title.notBlank}"
        )
        String title,

        @Size(
                max = 5000,
                message = "{validation.post.content.size}"
        )
        @Pattern(
                regexp = "(?s).*\\S.*",
                message = "{validation.post.content.notBlank}"
        )
        String content,

        @Size(
                max = 5,
                message = "{validation.post.tagIds.size}"
        )
        List<
                @NotNull(message = "{validation.post.tagId.notNull}")
                @Positive(message = "{validation.post.tagId.positive}")
                        Long
                > tagIds
) {}
