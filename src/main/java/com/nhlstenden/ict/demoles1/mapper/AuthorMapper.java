package com.nhlstenden.ict.demoles1.mapper;

import com.nhlstenden.ict.demoles1.dto.*;
import com.nhlstenden.ict.demoles1.model.Author;
import com.nhlstenden.ict.demoles1.model.Message;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AuthorMapper {
//    AuthorRequestDto toAuthorRequestDto(Author author);

    Author toAuthorEntity(CreateAuthorRequest createAuthorRequest);

    void updateAuthorFromDto(
            UpdateAuthorRequest dto,
            @MappingTarget Author author);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "messages", ignore = true)
    void updateAuthorFromEntity(Author values, @MappingTarget Author author);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "messages", ignore = true)
    @Mapping(target = "password", ignore = true)
    void updateNameFromEntity(Author values, @MappingTarget Author author);

    @Mapping(
            target = "firstname",
            expression = "java(extractFirstName(dto.fullname()))")
    @Mapping(
            target = "lastname",
            expression = "java(extractLastName(dto.fullname()))")
    void updateName(
            UpdateAuthorNameRequest dto,
            @MappingTarget Author author);

    @Named("extractFirstName")
    default String extractFirstName(String fullName) {
        return fullName.split(", ", 2)[0];
    }

    @Named("extractLastName")
    default String extractLastName(String fullName) {
        String[] parts = fullName.split(", ", 2);
        return parts.length > 1 ? parts[1] : "";
    }

    @Mapping(
            target = "name",
            expression = "java(author.getFirstname() + \" \" + author.getLastname())"
    )
    AuthorWithMessagesResponse toAuthorWithMessagesResponse(Author author);

    AuthorWithMessagesResponse.MessageDto toAuthorWithMessagesResponse(Message message);

    List<AuthorWithMessagesResponse> toAuthorWithMessagesResponses(List<Author> authors);

    AuthorResponse toAuthorResponse(Author author);

}
