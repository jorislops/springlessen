package com.nhlstenden.ict.demoles1.controller;


import com.nhlstenden.ict.demoles1.model.Message;
import com.nhlstenden.ict.demoles1.repository.IMessageRepository;
import com.nhlstenden.ict.demoles1.repository.MessageRepository;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {


    private final EntityManager entityManager;

    private final IMessageRepository messageRepository;

    public MessageController(IMessageRepository messageRepository, EntityManager entityManager) {
        this.messageRepository = messageRepository;
        this.entityManager = entityManager;
    }

    @GetMapping()
    public List<Message> helloWorld() {
        return messageRepository.getAll();
    }

    @GetMapping("/{id}")
    public Message getMessage(@PathVariable int id) {
        return entityManager.find(Message.class, (long) id);
     }

    @GetMapping("/byIndex")
    public Message getMessageByQueryParam(@RequestParam(name = "id", required = true) int id) {
        return entityManager.find(Message.class, (long) id);
    }


    @PostMapping()
    @Transactional
    @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public void createMessage(@RequestBody Message message) {
        entityManager.persist(message);
//        messageRepository.add(message);
    }


}
