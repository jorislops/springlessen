package com.nhlstenden.ict.demoles1.service;

import com.nhlstenden.ict.demoles1.model.Author;
import com.nhlstenden.ict.demoles1.model.Message;
import com.nhlstenden.ict.demoles1.repository.AuthorRepository;
import com.nhlstenden.ict.demoles1.repository.MessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataSeederTests {

    @Mock
    private AuthorRepository authorRepository;

    @Mock
    private MessageRepository messageRepository;

    private DataSeeder seeder;

    @BeforeEach
    void setUp() {
        seeder = new DataSeeder(messageRepository, authorRepository);
    }

    private void configure(int authors, int messages, float probability) {
        ReflectionTestUtils.setField(seeder, "NUMBER_OF_AUTHORS", authors);
        ReflectionTestUtils.setField(seeder, "NUMBER_OF_MESSAGES", messages);
        ReflectionTestUtils.setField(seeder, "AUTHOR_PROBABILITY", probability);
    }

    @Test
    void selectsRoundedSubsetInGenerationOrder() throws Exception {
        configure(5, 500, 0.5f);
        AtomicReference<List<Author>> authors = new AtomicReference<>();
        AtomicReference<List<Message>> messages = new AtomicReference<>();
        when(authorRepository.saveAll(any())).thenAnswer(invocation -> {
            authors.set(invocation.getArgument(0));
            return authors.get();
        });
        when(messageRepository.saveAll(any())).thenAnswer(invocation -> {
            messages.set(invocation.getArgument(0));
            return messages.get();
        });

        seeder.run();

        assertEquals(5, authors.get().size());
        assertEquals(500, messages.get().size());
        List<Author> selectedAuthors = authors.get().subList(0, 3);
        assertTrue(messages.get().stream().allMatch(message -> selectedAuthors.contains(message.getAuthor())));
        assertTrue(selectedAuthors.stream().allMatch(author ->
                messages.get().stream().anyMatch(message -> message.getAuthor() == author)));
    }

    @Test
    void rejectsEmptySubsetOnlyWhenMessagesAreRequested() throws Exception {
        configure(1, 1, 0.1f);
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> seeder.run());
        assertTrue(error.getMessage().contains("rounded subset"));
        verify(messageRepository, never()).saveAll(any());

        configure(0, 0, 0f);
        assertDoesNotThrow(() -> seeder.run());
        verify(messageRepository).saveAll(List.of());
    }

    @Test
    void rejectsInvalidProbability() {
        for (float probability : new float[]{-0.1f, 1.1f, Float.NaN}) {
            configure(5, 1, probability);
            IllegalStateException error = assertThrows(IllegalStateException.class, () -> seeder.run());
            assertTrue(error.getMessage().contains("between 0 and 1"));
        }
        verifyNoInteractions(authorRepository, messageRepository);
    }
}
