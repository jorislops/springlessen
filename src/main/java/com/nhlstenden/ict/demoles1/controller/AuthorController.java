package com.nhlstenden.ict.demoles1.controller;

import com.nhlstenden.ict.demoles1.dto.*;
import com.nhlstenden.ict.demoles1.mapper.AuthorMapper;
import com.nhlstenden.ict.demoles1.model.Author;
import com.nhlstenden.ict.demoles1.repository.AuthorRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/authors")
public class AuthorController {

    private final AuthorRepository authorRepository;

    private final AuthorMapper authorMapper;

    public AuthorController(AuthorRepository authorRepository, AuthorMapper authorMapper) {
        this.authorRepository = authorRepository;
        this.authorMapper = authorMapper;
    }

    @GetMapping
    public ResponseEntity<List<AuthorWithMessagesResponse>> getAuthors() {
        var authors = authorRepository.findAll();
        var dtos = authorMapper.toAuthorWithMessagesResponses(authors);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/includeMessages")
    public ResponseEntity<List<AuthorWithMessagesResponse>> getAuthorsIncludeMessages() {
        List<Author> authorsIncludeMessages = authorRepository.findAllIncludeMessages();
        List<AuthorWithMessagesResponse> dtos = authorMapper.toAuthorWithMessagesResponses(authorsIncludeMessages);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/byName")
    public ResponseEntity<List<AuthorWithMessagesResponse>> findAuthorsByName(@RequestParam(name = "name", required = true) String name) {
        var authors = authorRepository.findByFirstnameContainingIgnoreCaseOrLastnameContainingIgnoreCase(name, name);
        var dtos = authorMapper.toAuthorWithMessagesResponses(authors);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/byNameIncludeMessages")
    public ResponseEntity<List<AuthorWithMessagesResponse>> findAuthorsByNameIncludeMessages(@RequestParam(name = "name", required = true) String name) {
        var authors = authorRepository.findAuthorByNameContainingIgnoreCaseIncludeMessages(name);
        var dtos = authorMapper.toAuthorWithMessagesResponses(authors);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AuthorResponse> getAuthor(@PathVariable Long id) {
        var author = authorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Author not found"));
        var authorDto = authorMapper.toAuthorResponse(author);
        return ResponseEntity.ok(authorDto);
    }

    @GetMapping("/byIndex")
    public ResponseEntity<AuthorResponse> getAuthorByQueryParam(@RequestParam(name = "id") Long id) {
        var author = authorRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Author not found"));
        var authorDto = authorMapper.toAuthorResponse(author);
        return ResponseEntity.ok(authorDto);
    }

    @PostMapping
    @Transactional
    @ResponseStatus(HttpStatus.CREATED)
    public void createAuthor(@Valid @RequestBody CreateAuthorRequest authorCreateDto) {
        Author author = authorMapper.toAuthorEntity(authorCreateDto);
        authorRepository.save(author);
    }

    @DeleteMapping("/{id}")
    @Transactional
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAuthor(@PathVariable Long id) {
        authorRepository.deleteById(id);
    }

    @PutMapping("/{id}")
    @Transactional
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateAuthor(@PathVariable Long id, @Valid @RequestBody UpdateAuthorRequest authorRequest) {
        Author existingAuthor = authorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Author not found"));

        authorMapper.updateAuthorFromDto(authorRequest, existingAuthor);

        authorRepository.save(existingAuthor);
    }

    @PatchMapping("/{id}")
    @Transactional
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateAuthorName(@PathVariable Long id, @Valid @RequestBody UpdateAuthorNameRequest updateAuthorNameRequest) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Author not found"));


        authorMapper.updateName(updateAuthorNameRequest, author);

        authorRepository.save(author);
    }
}