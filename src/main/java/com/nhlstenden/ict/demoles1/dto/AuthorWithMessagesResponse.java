package com.nhlstenden.ict.demoles1.dto;

import java.io.Serializable;
import java.util.List;

/**
 * DTO for {@link com.nhlstenden.ict.demoles1.model.Author}
 */
public record AuthorWithMessagesResponse(Long id, String name, List<MessageDto> messages) implements Serializable {


  /**
   * DTO for {@link com.nhlstenden.ict.demoles1.model.Message}
   */
  public record MessageDto(String text) implements Serializable {
  }
}