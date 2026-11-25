package com.nhlstenden.ict.demoles1.service;

import com.nhlstenden.ict.demoles1.dto.AuthorCreateDto;
import com.nhlstenden.ict.demoles1.dto.Mapper;
import com.nhlstenden.ict.demoles1.model.Author;
import org.springframework.stereotype.Component;

@Component
public class AuthorCreateDtoMapper implements Mapper<Author, AuthorCreateDto> {
    @Override
    public Author toEntity(AuthorCreateDto dto) {
        return new Author(dto.name());
    }

    @Override
    public AuthorCreateDto toDto(Author entity) {
        return new AuthorCreateDto(entity.getName());
    }
}
