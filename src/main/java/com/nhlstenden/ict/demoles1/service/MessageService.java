package com.nhlstenden.ict.demoles1.service;

import com.nhlstenden.ict.demoles1.dto.CreateMessageRequest;
import com.nhlstenden.ict.demoles1.dto.MessageResponse;
import com.nhlstenden.ict.demoles1.dto.UpdateMessageRequest;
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
    public List<MessageResponse> getAll() {
        return messageRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MessageResponse getById(Long id) {
        return toResponse(findMessage(id));
    }

    @Transactional
    public MessageResponse create(CreateMessageRequest request) {
        Author author = authorRepository.findById(request.authorId())
                .orElseThrow(() -> new ResourceNotFoundException("Author", request.authorId()));
        Message message = new Message(request.text(), author);
        return toResponse(messageRepository.save(message));
    }

    @Transactional
    public void update(Long id, UpdateMessageRequest request) {
        findMessage(id).setText(request.text());
    }

    @Transactional
    public void delete(Long id) {
        messageRepository.delete(findMessage(id));
    }

    private Message findMessage(Long id) {
        return messageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Message", id));
    }

    private MessageResponse toResponse(Message message) {
        return new MessageResponse(message.getId(), message.getText());
    }
}
