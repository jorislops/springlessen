package com.nhlstenden.ict.demoles1.controller;

import com.nhlstenden.ict.demoles1.dto.*;
import com.nhlstenden.ict.demoles1.mapper.AuthorMapper;
import com.nhlstenden.ict.demoles1.model.Author;
import com.nhlstenden.ict.demoles1.service.AuthorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/authors")
public class AuthorController {

    private final AuthorService authorService;
    private final AuthorMapper authorMapper;

    public AuthorController(AuthorService authorService, AuthorMapper authorMapper) {
        this.authorService = authorService;
        this.authorMapper = authorMapper;
    }

    @GetMapping
    public ResponseEntity<List<AuthorWithMessagesResponse>> getAuthors() {
        List<Author> authors = authorService.getAll();
        List<AuthorWithMessagesResponse> responses =
                authorMapper.toAuthorWithMessagesResponses(authors);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/includeMessages")
    public ResponseEntity<List<AuthorWithMessagesResponse>> getAuthorsIncludeMessages() {
        List<Author> authors = authorService.getAll();
        List<AuthorWithMessagesResponse> responses =
                authorMapper.toAuthorWithMessagesResponses(authors);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/byName")
    public ResponseEntity<List<AuthorWithMessagesResponse>> findAuthorsByName(@RequestParam(name = "name", required = true) String name) {
        List<Author> authors = authorService.findByName(name);
        List<AuthorWithMessagesResponse> responses =
                authorMapper.toAuthorWithMessagesResponses(authors);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/byNameIncludeMessages")
    public ResponseEntity<List<AuthorWithMessagesResponse>> findAuthorsByNameIncludeMessages(@RequestParam(name = "name", required = true) String name) {
        List<Author> authors = authorService.findByName(name);
        List<AuthorWithMessagesResponse> responses =
                authorMapper.toAuthorWithMessagesResponses(authors);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AuthorResponse> getAuthor(@PathVariable Long id) {
        Author author = authorService.getById(id);
        AuthorResponse response = authorMapper.toAuthorResponse(author);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/byIndex")
    public ResponseEntity<AuthorResponse> getAuthorByQueryParam(@RequestParam(name = "id") Long id) {
        Author author = authorService.getById(id);
        AuthorResponse response = authorMapper.toAuthorResponse(author);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<AuthorResponse> createAuthor(@Valid @RequestBody CreateAuthorRequest request) {
        Author authorValues = authorMapper.toAuthorEntity(request);
        Author author = authorService.create(authorValues, request.passwordConfirm());
        AuthorResponse created = authorMapper.toAuthorResponse(author);
        String locationPath = "/api/authors/" + created.id();
        URI location = URI.create(locationPath);
        return ResponseEntity.created(location).body(created);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAuthor(@PathVariable Long id) {
        authorService.delete(id);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateAuthor(@PathVariable Long id, @Valid @RequestBody UpdateAuthorRequest authorRequest) {
        Author values = new Author();
        authorMapper.updateAuthorFromDto(authorRequest, values);
        authorService.update(id, values, authorRequest.passwordConfirm());
    }

    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateAuthorName(@PathVariable Long id, @Valid @RequestBody UpdateAuthorNameRequest updateAuthorNameRequest) {
        Author values = new Author();
        authorMapper.updateName(updateAuthorNameRequest, values);
        authorService.updateName(id, values);
    }

}