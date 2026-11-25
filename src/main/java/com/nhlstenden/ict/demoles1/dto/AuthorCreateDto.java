package com.nhlstenden.ict.demoles1.dto;

import java.io.Serializable;

/**
 * DTO for {@link com.nhlstenden.ict.demoles1.model.Author}
 */
public record AuthorCreateDto(String name) implements Serializable {
}