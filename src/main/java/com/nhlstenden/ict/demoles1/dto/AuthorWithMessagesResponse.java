package com.nhlstenden.ict.demoles1.dto;

import java.util.List;

/**
 * DTO for {@link com.nhlstenden.ict.demoles1.model.Author} and {@link com.nhlstenden.ict.demoles1.model.Message}
 */
public record AuthorWithMessagesResponse(Long id, String name, List<MessageResponse> messages) {
  public record MessageResponse(String text) {
  }
}