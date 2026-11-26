package com.nhlstenden.ict.demoles1.dto;

import java.io.Serializable;

/**
 * DTO for {@link com.nhlstenden.ict.demoles1.model.Author}
 */
public record CreateAuthorRequest(String firstname, String lastname, String password, String passwordConfirm) implements Serializable {
}

