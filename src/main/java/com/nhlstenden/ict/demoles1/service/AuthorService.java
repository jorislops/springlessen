package com.nhlstenden.ict.demoles1.service;

import com.nhlstenden.ict.demoles1.dto.AuthorResponse;
import com.nhlstenden.ict.demoles1.dto.AuthorWithMessagesResponse;
import com.nhlstenden.ict.demoles1.dto.CreateAuthorRequest;
import com.nhlstenden.ict.demoles1.dto.UpdateAuthorNameRequest;
import com.nhlstenden.ict.demoles1.dto.UpdateAuthorRequest;
import com.nhlstenden.ict.demoles1.exception.ResourceNotFoundException;
import com.nhlstenden.ict.demoles1.mapper.AuthorMapper;
import com.nhlstenden.ict.demoles1.model.Author;
import com.nhlstenden.ict.demoles1.repository.AuthorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthorService {
    private final AuthorRepository authorRepository;
    private final AuthorMapper authorMapper;

    public AuthorService(AuthorRepository authorRepository, AuthorMapper authorMapper) {
        this.authorRepository = authorRepository;
        this.authorMapper = authorMapper;
    }

    @Transactional(readOnly = true)
    public List<AuthorWithMessagesResponse> getAll() {
        return authorMapper.toAuthorWithMessagesResponses(
                authorRepository.findAllIncludeMessages());
    }

    @Transactional(readOnly = true)
    public AuthorResponse getById(Long id) {
        Author author = findAuthor(id);
        return authorMapper.toAuthorResponse(author);
    }

    @Transactional(readOnly = true)
    public List<AuthorWithMessagesResponse> findByName(String name) {
        return authorMapper.toAuthorWithMessagesResponses(
                authorRepository.findAuthorByNameContainingIgnoreCaseIncludeMessages(name));
    }

    @Transactional
    public AuthorResponse create(CreateAuthorRequest request) {
        validatePasswords(request.password(), request.passwordConfirm());
        Author author = authorMapper.toAuthorEntity(request);
        Author saved = authorRepository.save(author);
        return authorMapper.toAuthorResponse(saved);
    }

    @Transactional
    public void update(Long id, UpdateAuthorRequest request) {
        validatePasswords(request.password(), request.passwordConfirm());
        Author author = findAuthor(id);
        authorMapper.updateAuthorFromDto(request, author);
    }

    @Transactional
    public void updateName(Long id, UpdateAuthorNameRequest request) {
        Author author = findAuthor(id);
        authorMapper.updateName(request, author);
    }

    @Transactional
    public void delete(Long id) {
        Author author = findAuthor(id);
        authorRepository.delete(author);
    }

    private Author findAuthor(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author", id));
    }

    private void validatePasswords(String password, String confirmation) {
        if (!password.equals(confirmation)) {
            throw new IllegalArgumentException("Password confirmation must match password");
        }
    }
}
