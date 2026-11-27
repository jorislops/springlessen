package com.nhlstenden.ict.demoles1.dto;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;

import java.io.Serializable;

/**
 * DTO for {@link com.nhlstenden.ict.demoles1.model.Author}
 */
public record CreateAuthorRequest(
        @NotBlank(message = "Firstname is required")
        @Length(min = 1, max = 100, message = "Firstname must be between 1 and 100 characters")
        String firstname,

        @NotBlank(message = "Lastname is required")
        @Length(min = 1, max = 100, message = "Lastname must be between 1 and 100 characters")
        String lastname,


        @NotBlank(message = "Password is required")
        @Length(min = 6, max = 64, message = "Password must be between 6 and 64 characters")
        String password,

        @NotBlank(message = "Password confirmation is required")
        @Length(min = 6, max = 100, message = "Password confirmation must be between 6 and 100 characters")
        String passwordConfirm)
            implements Serializable {
}

