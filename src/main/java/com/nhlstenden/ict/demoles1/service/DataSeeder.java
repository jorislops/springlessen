package com.nhlstenden.ict.demoles1.service;

import com.nhlstenden.ict.demoles1.model.Author;
import com.nhlstenden.ict.demoles1.model.Message;
import com.nhlstenden.ict.demoles1.repository.AuthorRepository;
import com.nhlstenden.ict.demoles1.repository.MessageRepository;
import jakarta.transaction.Transactional;
import net.datafaker.Faker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

@Component
@Profile("dev")
public class DataSeeder implements CommandLineRunner {

    private final MessageRepository messageRepository;
    private final AuthorRepository authorRepository;

    @Value("${data-seeder.number-of-authors:3}")
    private int NUMBER_OF_AUTHORS;

    @Value("${data-seeder.number-of-messages:10}")
    private int NUMBER_OF_MESSAGES;

    @Value("${data-seeder.author-probability:0.8}")
    private float AUTHOR_PROBABILITY;

    public DataSeeder(MessageRepository messageRepository, AuthorRepository authorRepository) {
        this.messageRepository = messageRepository;
        this.authorRepository = authorRepository;
    }

    @Override
    //this annotation is needed to make sure that the author and message are saved in the same transaction, otherwise detached entity exception will be thrown when saving the message with an author that is not yet saved.
    @Transactional
    public void run(String... args) throws Exception {
        if (!Float.isFinite(AUTHOR_PROBABILITY) || AUTHOR_PROBABILITY < 0 || AUTHOR_PROBABILITY > 1) {
            throw new IllegalStateException("data-seeder.author-probability must be between 0 and 1.");
        }

        var faker = new Faker(new Random(42));

        var authors =
                IntStream.rangeClosed(1, NUMBER_OF_AUTHORS)
                    .mapToObj(_ ->
                            new Author(faker.name().firstName(), faker.name().lastName(), faker.credentials().password())
                    )
                    .toList();

        //make sure to save the authors first, so that they have an ID when we assign them to messages
        //otherwise, only authors with message will be saved.
        authorRepository.saveAll(authors);

        int subsetSize = Math.round(authors.size() * AUTHOR_PROBABILITY);
        final List<Author> subSetOfAuthors = authors.subList(0, subsetSize);

        if (NUMBER_OF_MESSAGES > 0 && subSetOfAuthors.isEmpty()) {
            throw new IllegalStateException(
                    "Cannot seed messages because no authors were selected. "
                            + "Increase data-seeder.number-of-authors or "
                            + "data-seeder.author-probability so the rounded subset contains at least one author."
            );
        }

        var messages =
                IntStream
                        .rangeClosed(1, NUMBER_OF_MESSAGES)
                        .mapToObj(_ -> {
                            var message = new Message(faker.lorem().sentence());
                            message.setAuthor(subSetOfAuthors.get(faker.random().nextInt(subSetOfAuthors.size())));
                            return message;
                        })
                        .toList();

        messageRepository.saveAll(messages);
    }
}
