package com.nhlstenden.ict.demoles1.service;

import com.nhlstenden.ict.demoles1.exception.ResourceNotFoundException;
import com.nhlstenden.ict.demoles1.exception.PasswordMismatchException;
import com.nhlstenden.ict.demoles1.dto.UpdateAuthorRequest;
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
    public List<Author> getAll() {
        return authorRepository.findAllIncludeMessages();
    }

    @Transactional(readOnly = true)
    public Author getById(Long id) {
        return findAuthor(id);
    }

    @Transactional(readOnly = true)
    public List<Author> findByName(String name) {
        return authorRepository.findAuthorByNameContainingIgnoreCaseIncludeMessages(name);
    }

    @Transactional
    public Author create(Author author, String passwordConfirmation) {
        validatePasswordConfirmation(author.getPassword(), passwordConfirmation);
        return authorRepository.save(author);
    }

    @Transactional
    public void update(Long id, UpdateAuthorRequest request) {
        validatePasswordConfirmation(request.password(), request.passwordConfirm());
        Author author = findAuthor(id);
        authorMapper.updateAuthorFromDto(request, author);
    }

    @Transactional
    public void updateName(Long id, Author values) {
        Author author = findAuthor(id);
        authorMapper.updateNameFromEntity(values, author);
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

    private void validatePasswordConfirmation(String password, String confirmation) {
        if (password == null || confirmation == null || !password.equals(confirmation)) {
            throw new PasswordMismatchException();
        }
    }
}
