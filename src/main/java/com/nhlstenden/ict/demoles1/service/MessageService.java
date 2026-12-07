package com.nhlstenden.ict.demoles1.service;

import com.nhlstenden.ict.demoles1.exception.ResourceNotFoundException;
import com.nhlstenden.ict.demoles1.dto.MessageResponse;
import com.nhlstenden.ict.demoles1.mapper.MessageMapper;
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
    private final MessageMapper messageMapper;

    public MessageService(MessageRepository messageRepository, AuthorRepository authorRepository,
                          MessageMapper messageMapper) {
        this.messageRepository = messageRepository;
        this.authorRepository = authorRepository;
        this.messageMapper = messageMapper;
    }

    @Transactional(readOnly = true)
    public List<MessageResponse> getAll() {
        return messageMapper.toMessageResponses(messageRepository.findAll());
    }

    @Transactional(readOnly = true)
    public MessageResponse getById(Long id) {
        return messageMapper.toMessageResponse(findMessage(id));
    }

    @Transactional
    public MessageResponse create(String text, Long authorId) {
        Author author = authorRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Author", authorId));
        return messageMapper.toMessageResponse(messageRepository.save(new Message(text, author)));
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
