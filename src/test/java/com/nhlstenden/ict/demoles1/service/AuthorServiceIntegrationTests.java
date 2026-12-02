package com.nhlstenden.ict.demoles1.service;

import com.nhlstenden.ict.demoles1.dto.UpdateAuthorRequest;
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
        Author ada = authorService.create(new Author("Ada", "Lovelace", "password"), "password");
        authorService.create(new Author("Grace", "Hopper", "password"), "password");
        messageRepository.save(new Message("First message", ada));
        messageRepository.save(new Message("Second message", ada));

        List<Author> authors = authorService.getAll();

        assertEquals(2, authors.size());
        Author loadedAda = authors.stream().filter(author -> author.getId().equals(ada.getId())).findFirst().orElseThrow();
        assertEquals(List.of("First message", "Second message"),
                loadedAda.getMessages().stream().map(Message::getText).sorted().toList());
        Author grace = authors.stream().filter(author -> author.getFirstname().equals("Grace")).findFirst().orElseThrow();
        assertTrue(grace.getMessages().isEmpty());
    }

    @Test
    void findByNameMatchesEitherNameIgnoringCaseAndLoadsMessages() {
        Author author = authorService.create(new Author("Ada", "Lovelace", "password"), "password");
        authorService.create(new Author("Grace", "Hopper", "password"), "password");
        messageRepository.save(new Message("Hello", author));

        List<Author> byFirstName = authorService.findByName("aDA");
        List<Author> byLastName = authorService.findByName("LOVE");

        assertEquals(1, byFirstName.size());
        assertEquals(author.getId(), byFirstName.getFirst().getId());
        assertEquals("Hello", byFirstName.getFirst().getMessages().getFirst().getText());
        assertEquals(1, byLastName.size());
        assertEquals(author.getId(), byLastName.getFirst().getId());
        assertEquals("Hello", byLastName.getFirst().getMessages().getFirst().getText());
        assertTrue(authorService.findByName("no-match").isEmpty());
    }

    @Test
    void createAndUpdatePersistChangesAcrossTransactions() {
        Author created = authorService.create(new Author("Ada", "Lovelace", "old-password"), "old-password");
        assertNotNull(created.getId());

        authorService.update(created.getId(),
                new UpdateAuthorRequest("Grace", "Hopper", "new-password", "new-password"));

        Author loaded = authorService.getById(created.getId());
        assertEquals("Grace", loaded.getFirstname());
        assertEquals("Hopper", loaded.getLastname());
        assertEquals("new-password", loaded.getPassword());
    }

    @Test
    void updateNamePreservesPasswordAndMessages() {
        Author author = authorService.create(new Author("Ada", "Lovelace", "password"), "password");
        messageRepository.save(new Message("Hello", author));

        authorService.updateName(author.getId(), new Author("Grace", "Hopper", "ignored"));

        Author loaded = authorService.getAll().getFirst();
        assertEquals(author.getId(), loaded.getId());
        assertEquals("Grace", loaded.getFirstname());
        assertEquals("Hopper", loaded.getLastname());
        assertEquals("password", loaded.getPassword());
        assertEquals("Hello", loaded.getMessages().getFirst().getText());
    }

    @Test
    void passwordMismatchDoesNotCreateOrUpdateAuthor() {
        assertThrows(PasswordMismatchException.class,
                () -> authorService.create(new Author("Ada", "Lovelace", "password"), "different"));
        assertTrue(authorService.getAll().isEmpty());

        Author author = authorService.create(new Author("Ada", "Lovelace", "password"), "password");
        assertThrows(PasswordMismatchException.class, () -> authorService.update(author.getId(),
                new UpdateAuthorRequest("Grace", "Hopper", "new-password", "different")));
        Author loaded = authorService.getById(author.getId());
        assertEquals("Ada", loaded.getFirstname());
        assertEquals("Lovelace", loaded.getLastname());
        assertEquals("password", loaded.getPassword());
    }

    @Test
    void deleteRemovesAuthorAndSubsequentLookupFails() {
        Author author = authorService.create(new Author("Ada", "Lovelace", "password"), "password");

        authorService.delete(author.getId());

        assertTrue(authorService.getAll().isEmpty());
        assertThrows(ResourceNotFoundException.class, () -> authorService.getById(author.getId()));
        assertThrows(ResourceNotFoundException.class, () -> authorService.delete(author.getId()));
    }
}
