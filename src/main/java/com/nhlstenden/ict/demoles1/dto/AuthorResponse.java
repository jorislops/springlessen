package com.nhlstenden.ict.demoles1.dto;

import java.io.Serializable;

/**
 * DTO for {@link com.nhlstenden.ict.demoles1.model.Author}
 */
public record AuthorResponse(Long id, String firstname, String lastname) implements Serializable {
}