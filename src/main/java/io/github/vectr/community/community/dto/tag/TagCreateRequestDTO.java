package io.github.vectr.community.community.dto.tag;

import jakarta.validation.constraints.*;

public record TagCreateRequestDTO(
        @NotBlank
        @Size(min = 2, max = 20)
        @Pattern(regexp = "^\\S+$")
        String name
) {}
