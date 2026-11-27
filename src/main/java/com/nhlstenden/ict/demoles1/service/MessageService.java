package com.nhlstenden.ict.demoles1.service;

import com.nhlstenden.ict.demoles1.exception.ResourceNotFoundException;
import com.nhlstenden.ict.demoles1.model.Author;
import com.nhlstenden.ict.demoles1.model.Message;
import com.nhlstenden.ict.demoles1.repository.AuthorRepository;
import com.nhlstenden.ict.demoles1.repository.MessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MessageService {
    private final MessageRepository messageRepository;
    private final AuthorRepository authorRepository;

    public MessageService(MessageRepository messageRepository, AuthorRepository authorRepository) {
        this.messageRepository = messageRepository;
        this.authorRepository = authorRepository;
    }

    @Transactional(readOnly = true)
    public List<Message> getAll() {
        return messageRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Message getById(Long id) {
        return findMessage(id);
    }

    @Transactional
    public Message create(String text, Long authorId) {
        Author author = authorRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Author", authorId));
        return messageRepository.save(new Message(text, author));
    }

    @Transactional
    public void update(Long id, String text) {
        findMessage(id).setText(text);
    }

    @Transactional
    public void delete(Long id) {
        messageRepository.delete(findMessage(id));
    }

    private Message findMessage(Long id) {
        return messageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Message", id));
    }

}
