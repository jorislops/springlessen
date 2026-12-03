package com.nhlstenden.ict.demoles1.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;

import java.io.Serializable;

/**
 * DTO for {@link com.nhlstenden.ict.demoles1.model.Author}
 */
public record UpdateAuthorNameRequest(
        @Valid
        @NotBlank(message = "Fullname is required")
        @Length(min = 3, max = 50, message = "Fullname must be between 1 and 100 characters")
        String fullname) {
}
