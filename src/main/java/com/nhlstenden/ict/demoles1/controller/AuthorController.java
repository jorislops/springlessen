package com.nhlstenden.ict.demoles1.controller;

import com.nhlstenden.ict.demoles1.dto.AuthorCreateDto;
import com.nhlstenden.ict.demoles1.model.Author;
import com.nhlstenden.ict.demoles1.repository.AuthorRepository;
import com.nhlstenden.ict.demoles1.service.AuthorCreateDtoMapper;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/authors")
public class AuthorController {

    private final AuthorRepository authorRepository;
    private final AuthorCreateDtoMapper authorCreateDtoMapper;

    public AuthorController(AuthorRepository authorRepository, AuthorCreateDtoMapper authorCreateDtoMapper) {
        this.authorRepository = authorRepository;
        this.authorCreateDtoMapper = authorCreateDtoMapper;
    }

    @GetMapping
    public ResponseEntity<List<Author>> getAuthors() {
        return ResponseEntity.ok(authorRepository.findAll());
    }

    @GetMapping("/includeMessages")
    public ResponseEntity<List<Author>> getAuthorsIncludeMessages() {
        return ResponseEntity.ok(authorRepository.findAllIncludeMessages());
    }

    @GetMapping("/byName")
    public ResponseEntity<List<Author>> findAuthorsByName(@RequestParam(name = "name", required = true) String name) {
        return ResponseEntity.ok(authorRepository.findAuthorByNameContainingIgnoreCase(name));
    }

    @GetMapping("/byNameIncludeMessages")
    public ResponseEntity<List<Author>> findAuthorsByNameIncludeMessages(@RequestParam(name = "name", required = true) String name) {
        return ResponseEntity.ok(authorRepository.findAuthorByNameContainingIgnoreCaseIncludeMessages(name));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Author> getAuthor(@PathVariable Long id) {
        return ResponseEntity.of(authorRepository.findById(id));
    }

    @GetMapping("/byIndex")
    public ResponseEntity<Author> getAuthorByQueryParam(@RequestParam(name = "id") Long id) {
        return ResponseEntity.of(authorRepository.findById(id));
    }

    @PostMapping
    @Transactional
    @ResponseStatus(HttpStatus.CREATED)
    public void createAuthor(@RequestBody AuthorCreateDto authorCreateDto) {
        Author author = authorCreateDtoMapper.toEntity(authorCreateDto);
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
    public void updateAuthor(@PathVariable Long id, @RequestBody Author author) {
        Author existingAuthor = authorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Author not found"));
        existingAuthor.setName(author.getName());
        authorRepository.save(existingAuthor);
    }

    @PatchMapping("/{id}")
    @Transactional
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateAuthorName(@PathVariable Long id, @RequestBody String name) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Author not found"));
        author.setName(name);
        authorRepository.save(author);
    }
}