package com.nhlstenden.ict.demoles1.service;

import com.nhlstenden.ict.demoles1.model.Author;
import com.nhlstenden.ict.demoles1.model.Message;
import com.nhlstenden.ict.demoles1.repository.AuthorRepository;
import com.nhlstenden.ict.demoles1.repository.MessageRepository;
import net.datafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Random;
import java.util.stream.IntStream;

@Component
@Profile("dev")
public class DataSeeder implements CommandLineRunner {

    private final MessageRepository messageRepository;

    public DataSeeder(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        var faker = new Faker(new Random(42));

        var authors =
                IntStream.rangeClosed(1, 3)
                    .mapToObj(_ -> new Author(faker.name().firstName() + " " +faker.name().lastName()))
                    .toList();

        var messages =
                IntStream
                        .rangeClosed(1, 10)
                        .mapToObj(_ -> {
                            var message = new Message(faker.lorem().sentence());
                            message.setAuthor(authors.get(faker.random().nextInt(authors.size())));
                            return message;
                        })
                        .toList();

        messageRepository.saveAll(messages);
    }
}

