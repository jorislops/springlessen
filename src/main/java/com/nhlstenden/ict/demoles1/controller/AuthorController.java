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
import java.util.Optional;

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
        return ResponseEntity.ok(authorService.getAll());
    }

    @GetMapping("/includeMessages")
    public ResponseEntity<List<AuthorWithMessagesResponse>> getAuthorsIncludeMessages() {
        return ResponseEntity.ok(authorService.getAll());
    }

    @GetMapping("/byName")
    public ResponseEntity<List<AuthorWithMessagesResponse>> findAuthorsByName(@RequestParam(name = "name", required = true) String name) {
        return ResponseEntity.ok(authorService.findByName(name));
    }

    @GetMapping("/byNameIncludeMessages")
    public ResponseEntity<List<AuthorWithMessagesResponse>> findAuthorsByNameIncludeMessages(@RequestParam(name = "name", required = true) String name) {
        return ResponseEntity.ok(authorService.findByName(name));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AuthorResponse> getAuthor(@PathVariable Long id) {
        return ResponseEntity.ok(authorService.getById(id));
    }

    @GetMapping("/byIndex")
    public ResponseEntity<AuthorResponse> getAuthorByQueryParam(@RequestParam(name = "id") Long id) {
        return ResponseEntity.ok(authorService.getById(id));
    }

    @PostMapping
    public ResponseEntity<AuthorResponse> createAuthor(@Valid @RequestBody CreateAuthorRequest request) {
        AuthorResponse created = authorService.create(
                authorMapper.toAuthorEntity(request), request.passwordConfirm());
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
        authorService.update(id, authorRequest);
    }

    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateAuthorName(@PathVariable Long id, @Valid @RequestBody UpdateAuthorNameRequest updateAuthorNameRequest) {
        Author values = new Author();
        authorMapper.updateName(updateAuthorNameRequest, values);
        authorService.updateName(id, values);
    }

}