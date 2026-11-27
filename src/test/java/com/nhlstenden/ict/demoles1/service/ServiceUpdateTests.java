package com.nhlstenden.ict.demoles1.service;

import com.nhlstenden.ict.demoles1.exception.ResourceNotFoundException;
import com.nhlstenden.ict.demoles1.exception.PasswordMismatchException;
import com.nhlstenden.ict.demoles1.mapper.AuthorMapperImpl;
import com.nhlstenden.ict.demoles1.model.Author;
import com.nhlstenden.ict.demoles1.model.Message;
import com.nhlstenden.ict.demoles1.repository.AuthorRepository;
import com.nhlstenden.ict.demoles1.repository.MessageRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class ServiceUpdateTests {
    private final AuthorRepository authors = mock(AuthorRepository.class);
    private final MessageRepository messages = mock(MessageRepository.class);
    private final AuthorService authorService = new AuthorService(authors, new AuthorMapperImpl());
    private final MessageService messageService = new MessageService(messages, authors);

    @Test
    void authorUpdatesPreserveIdentityAndMessages() {
        Author existing = new Author("Old", "Name", "old-password");
        existing.setId(1L);
        Message message = new Message("Hello", existing);
        existing.setMessages(List.of(message));
        when(authors.findById(1L)).thenReturn(Optional.of(existing));

        Author values = new Author("New", "Surname", "new-password");
        values.setId(99L);
        values.setMessages(List.of(new Message("Other")));
        authorService.update(1L, values, "new-password");
        assertThat(existing.getId()).isEqualTo(1L);
        assertThat(existing.getMessages()).containsExactly(message);
        assertThat(existing.getFirstname()).isEqualTo("New");
        assertThat(existing.getLastname()).isEqualTo("Surname");
        assertThat(existing.getPassword()).isEqualTo("new-password");

        Author nameValues = new Author("Grace", "Hopper", "ignored-password");
        nameValues.setId(99L);
        nameValues.setMessages(List.of(new Message("Other")));
        authorService.updateName(1L, nameValues);
        assertThat(existing.getFirstname()).isEqualTo("Grace");
        assertThat(existing.getLastname()).isEqualTo("Hopper");
        assertThat(existing.getPassword()).isEqualTo("new-password");
        assertThat(existing.getId()).isEqualTo(1L);
        assertThat(existing.getMessages()).containsExactly(message);
        verify(authors, never()).save(any(Author.class));
    }

    @Test
    void mismatchedPasswordsFailInTheService() {
        Author author = new Author("Ada", "Lovelace", "secret");

        assertThatThrownBy(() -> authorService.create(author, "different"))
                .isInstanceOf(PasswordMismatchException.class);
        assertThatThrownBy(() -> authorService.update(1L, author, "different"))
                .isInstanceOf(PasswordMismatchException.class);
    }

    @Test
    void messageUpdatePreservesAuthorAndMissingAuthorFailsCreation() {
        Author author = new Author("Ada", "Lovelace", "secret");
        Message message = new Message("Old", author);
        message.setId(2L);
        when(messages.findById(2L)).thenReturn(Optional.of(message));
        when(authors.findById(9L)).thenReturn(Optional.empty());

        messageService.update(2L, "New");
        assertThat(message.getId()).isEqualTo(2L);
        assertThat(message.getText()).isEqualTo("New");
        assertThat(message.getAuthor()).isSameAs(author);
        assertThatThrownBy(() -> messageService.create("Hello", 9L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void authorReadsUseQueriesThatFetchMessages() {
        authorService.getAll();
        authorService.findByName("Ada");
        verify(authors).findAllIncludeMessages();
        verify(authors).findAuthorByNameContainingIgnoreCaseIncludeMessages("Ada");
    }
}
