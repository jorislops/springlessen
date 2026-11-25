package com.nhlstenden.ict.demoles1.repository;

import com.nhlstenden.ict.demoles1.model.Message;

import java.util.List;

public interface IMessageRepository {
    List<Message> getAll();

    void add(Message message);

    boolean delete(int messageId);
}
