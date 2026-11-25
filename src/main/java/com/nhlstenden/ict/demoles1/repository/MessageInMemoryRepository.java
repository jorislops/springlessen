package com.nhlstenden.ict.demoles1.repository;


import com.nhlstenden.ict.demoles1.model.Message;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;


@Repository
public class MessageInMemoryRepository implements IMessageRepository {
    private final List<Message> messages = new ArrayList<>();

    public MessageInMemoryRepository() {
        messages.add(new Message(1L, "Message 1"));
        messages.add(new Message(2L, "Message 2"));
    }


    @Override
    public List<Message> getAll() {
        return messages;
    }


    @Override
    public void add(Message message) {
        long newId = messages.stream()
                .mapToLong(Message::getId)
                .max()
                .orElse(0) + 1;
        message.setId(newId);
        messages.add(message);
    }

    @Override
    public boolean delete(int messageId) {
        var messageToRemove = messages.stream()
                .filter(message -> message.getId() == messageId)
                .findFirst();

        if(messageToRemove.isPresent()) {
            messages.remove(messageToRemove.get());
            return true;
        }

        return false;
    }
}

