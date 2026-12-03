package com.nhlstenden.ict.demoles1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO for {@link com.nhlstenden.ict.demoles1.model.Author}
 */
public record CreateMessageRequest(
        @NotBlank(message = "Text is required")
        @Size(max = 1000, message = "Text must be at most 1000 characters")
        String text,

        @NotNull(message = "Author id is required")
        Long authorId
) {
}
