package com.nhlstenden.ict.demoles1.service;

import com.nhlstenden.ict.demoles1.dto.UpdateAuthorRequest;
import com.nhlstenden.ict.demoles1.dto.AuthorResponse;
import com.nhlstenden.ict.demoles1.dto.AuthorWithMessagesResponse;
import com.nhlstenden.ict.demoles1.exception.PasswordMismatchException;
import com.nhlstenden.ict.demoles1.exception.ResourceNotFoundException;
import com.nhlstenden.ict.demoles1.model.Author;
import com.nhlstenden.ict.demoles1.model.Message;
import com.nhlstenden.ict.demoles1.repository.AuthorRepository;
import com.nhlstenden.ict.demoles1.repository.MessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.open-in-view=false"
})
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Testcontainers
class AuthorServiceIntegrationTests {

    @Container
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private AuthorService authorService;

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private MessageRepository messageRepository;

    @BeforeEach
    void clearDatabase() {
        messageRepository.deleteAll();
        authorRepository.deleteAll();
    }

    @Test
    void getAllReturnsAuthorsWithMessagesAfterTransactionEnds() {
        AuthorResponse createdAda = authorService.create(new Author("Ada", "Lovelace", "password"), "password");
        authorService.create(new Author("Grace", "Hopper", "password"), "password");
        Author ada = authorRepository.findById(createdAda.id()).orElseThrow();
        messageRepository.save(new Message("First message", ada));
        messageRepository.save(new Message("Second message", ada));

        List<AuthorWithMessagesResponse> authors = authorService.getAll();

        assertEquals(2, authors.size());
        AuthorWithMessagesResponse loadedAda = authors.stream()
                .filter(author -> author.id().equals(ada.getId())).findFirst().orElseThrow();
        assertEquals(List.of("First message", "Second message"),
                loadedAda.messages().stream().map(AuthorWithMessagesResponse.MessageResponse::text).sorted().toList());
        AuthorWithMessagesResponse grace = authors.stream()
                .filter(author -> author.name().equals("Grace Hopper")).findFirst().orElseThrow();
        assertTrue(grace.messages().isEmpty());
    }

    @Test
    void findByNameMatchesEitherNameIgnoringCaseAndLoadsMessages() {
        AuthorResponse created = authorService.create(new Author("Ada", "Lovelace", "password"), "password");
        authorService.create(new Author("Grace", "Hopper", "password"), "password");
        Author author = authorRepository.findById(created.id()).orElseThrow();
        messageRepository.save(new Message("Hello", author));

        List<AuthorWithMessagesResponse> byFirstName = authorService.findByName("aDA");
        List<AuthorWithMessagesResponse> byLastName = authorService.findByName("LOVE");

        assertEquals(1, byFirstName.size());
        assertEquals(author.getId(), byFirstName.getFirst().id());
        assertEquals("Hello", byFirstName.getFirst().messages().getFirst().text());
        assertEquals(1, byLastName.size());
        assertEquals(author.getId(), byLastName.getFirst().id());
        assertEquals("Hello", byLastName.getFirst().messages().getFirst().text());
        assertTrue(authorService.findByName("no-match").isEmpty());
    }

    @Test
    void createAndUpdatePersistChangesAcrossTransactions() {
        AuthorResponse created = authorService.create(new Author("Ada", "Lovelace", "old-password"), "old-password");
        assertNotNull(created.id());

        authorService.update(created.id(),
                new UpdateAuthorRequest("Grace", "Hopper", "new-password", "new-password"));

        AuthorResponse loaded = authorService.getById(created.id());
        assertEquals(new AuthorResponse(created.id(), "Grace", "Hopper"), loaded);
    }

    @Test
    void updateNamePreservesPasswordAndMessages() {
        AuthorResponse createdAuthor = authorService.create(new Author("Ada", "Lovelace", "password"), "password");
        Author author = authorRepository.findById(createdAuthor.id()).orElseThrow();
        messageRepository.save(new Message("Hello", author));

        authorService.updateName(author.getId(), new Author("Grace", "Hopper", "ignored"));

        AuthorWithMessagesResponse loaded = authorService.getAll().getFirst();
        assertEquals(author.getId(), loaded.id());
        assertEquals("Grace Hopper", loaded.name());
        assertEquals("Hello", loaded.messages().getFirst().text());
    }

    @Test
    void passwordMismatchDoesNotCreateOrUpdateAuthor() {
        assertThrows(PasswordMismatchException.class,
                () -> authorService.create(new Author("Ada", "Lovelace", "password"), "different"));
        assertTrue(authorService.getAll().isEmpty());

        AuthorResponse author = authorService.create(new Author("Ada", "Lovelace", "password"), "password");
        assertThrows(PasswordMismatchException.class, () -> authorService.update(author.id(),
                new UpdateAuthorRequest("Grace", "Hopper", "new-password", "different")));
        AuthorResponse loaded = authorService.getById(author.id());
        assertEquals(new AuthorResponse(author.id(), "Ada", "Lovelace"), loaded);
    }

    @Test
    void deleteRemovesAuthorAndSubsequentLookupFails() {
        AuthorResponse author = authorService.create(new Author("Ada", "Lovelace", "password"), "password");

        authorService.delete(author.id());

        assertTrue(authorService.getAll().isEmpty());
        assertThrows(ResourceNotFoundException.class, () -> authorService.getById(author.id()));
        assertThrows(ResourceNotFoundException.class, () -> authorService.delete(author.id()));
    }
}
