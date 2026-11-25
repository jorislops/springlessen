package com.nhlstenden.ict.demoles1.controller;


import com.nhlstenden.ict.demoles1.model.Message;
import com.nhlstenden.ict.demoles1.repository.IMessageRepository;
import com.nhlstenden.ict.demoles1.repository.MessageRepository;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageRepository messageRepository;

    public MessageController(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    @GetMapping
    public ResponseEntity<List<Message>> getMessages() {
        return ResponseEntity.ok(messageRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Message> getMessage(@PathVariable int id) {
        return ResponseEntity.of(messageRepository.findById((long) id));
    }

    @GetMapping("/byIndex")
    public ResponseEntity<Message> getMessageByQueryParam(@RequestParam(name = "id", required = true) int id) {
        return ResponseEntity.of(messageRepository.findById((long) id));
    }

    @PostMapping()
    @Transactional
    @ResponseStatus(HttpStatus.CREATED)
    public void createMessage(@RequestBody Message message) {
        messageRepository.save(message);
    }

    @DeleteMapping("/{id}")
    @Transactional
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMessage(@PathVariable int id) {
        messageRepository.deleteById((long) id);
    }

    @PutMapping("/{id}")
    @Transactional
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateMessage(@PathVariable int id, @RequestBody Message message) {
        messageRepository.save(message);
    }

    @PatchMapping("/{id}")
    @Transactional
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateMessageText(@PathVariable int id, @RequestBody String text) {
        Message message = messageRepository.findById((long) id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Message not found"));

        message.setText(text);
        messageRepository.save(message);
    }
}
