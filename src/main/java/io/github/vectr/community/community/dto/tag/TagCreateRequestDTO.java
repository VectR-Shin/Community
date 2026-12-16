package io.github.vectr.community.community.dto.tag;

import jakarta.validation.constraints.*;

public record TagCreateRequestDTO(

        @NotBlank(message = "{validation.tag.name.notBlank}")
        @Size(min = 2, max = 20, message = "{validation.tag.name.size}")
        @Pattern(regexp = "^\\S+$", message = "{validation.tag.name.noWhitespace}")
        String name

) {}
