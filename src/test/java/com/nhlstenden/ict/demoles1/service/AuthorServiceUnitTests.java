package com.nhlstenden.ict.demoles1.service;

import com.nhlstenden.ict.demoles1.dto.UpdateAuthorRequest;
import com.nhlstenden.ict.demoles1.exception.PasswordMismatchException;
import com.nhlstenden.ict.demoles1.mapper.AuthorMapper;
import com.nhlstenden.ict.demoles1.model.Author;
import com.nhlstenden.ict.demoles1.repository.AuthorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthorServiceUnitTests {

    @Mock
    private AuthorRepository authorRepository;

    @Mock
    private AuthorMapper authorMapper;

    private AuthorService authorService;

    @BeforeEach
    void setUp() {
//      Je kan ook Mocks handmatig aanmaken, ipv @Mock annotation icm @ExtendWith(MockitoExtension.class).
//        var authorRepository = Mockito.mock(AuthorRepository.class);
//        var authorMapper = Mockito.mock(AuthorMapper.class);

        authorService = new AuthorService(authorRepository, authorMapper);
    }

    @Test
    void createRejectsMismatchedOrNullPasswords() {
        Author author = new Author("Ada", "Lovelace", "password");

        assertThrows(PasswordMismatchException.class, () -> authorService.create(author, "different"));
        assertThrows(PasswordMismatchException.class, () -> authorService.create(author, null));
        author.setPassword(null);
        assertThrows(PasswordMismatchException.class, () -> authorService.create(author, null));
    }

    @Test
    void updateRejectsMismatchedOrNullPasswords() {
        UpdateAuthorRequest mismatch = new UpdateAuthorRequest("Ada", "Lovelace", "password", "different");
        UpdateAuthorRequest missingConfirmation = new UpdateAuthorRequest("Ada", "Lovelace", "password", null);
        UpdateAuthorRequest missingPassword = new UpdateAuthorRequest("Ada", "Lovelace", null, null);

        assertThrows(PasswordMismatchException.class, () -> authorService.update(1L, mismatch));
        assertThrows(PasswordMismatchException.class, () -> authorService.update(1L, missingConfirmation));
        assertThrows(PasswordMismatchException.class, () -> authorService.update(1L, missingPassword));
    }
}
