package com.nhlstenden.ict.demoles1.service;

import com.nhlstenden.ict.demoles1.model.Author;
import com.nhlstenden.ict.demoles1.model.Message;
import com.nhlstenden.ict.demoles1.repository.AuthorRepository;
import com.nhlstenden.ict.demoles1.repository.MessageRepository;
import jakarta.transaction.Transactional;
import net.datafaker.Faker;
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

    public DataSeeder(MessageRepository messageRepository, AuthorRepository authorRepository) {
        this.messageRepository = messageRepository;
        this.authorRepository = authorRepository;
    }

    @Override
    //this annotation is needed to make sure that the author and message are saved in the same transaction, otherwise detached entity exception will be thrown when saving the message with an author that is not yet saved.
    @Transactional
    public void run(String... args) throws Exception {
        var faker = new Faker(new Random(42));

        var authors =
                IntStream.rangeClosed(1, 10)
                    .mapToObj(_ -> new Author(faker.name().firstName() + " " +faker.name().lastName()))
                    .toList();

        //make sure to save the authors first, so that they have an ID when we assign them to messages
        //otherwise, only others with message will be saved.
        authorRepository.saveAll(authors);

        final List<Author> subSetOfAuthors =
                authors.stream()
                .filter(author -> faker.random().nextDouble(0, 1) < 0.8)
                        .toList();

        var messages =
                IntStream
                        .rangeClosed(1, 30)
                        .mapToObj(_ -> {
                            var message = new Message(faker.lorem().sentence());
                            message.setAuthor(subSetOfAuthors.get(faker.random().nextInt(subSetOfAuthors.size())));
                            return message;
                        })
                        .toList();

        messageRepository.saveAll(messages);
    }
}

