package com.nhlstenden.ict.demoles1.controller;


import com.nhlstenden.ict.demoles1.dto.CreateMessageRequest;
import com.nhlstenden.ict.demoles1.dto.MessageResponse;
import com.nhlstenden.ict.demoles1.dto.UpdateMessageRequest;
import com.nhlstenden.ict.demoles1.model.Message;
import com.nhlstenden.ict.demoles1.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @GetMapping
    public ResponseEntity<List<MessageResponse>> getMessages() {
        return ResponseEntity.ok(messageService.getAll().stream().map(this::toResponse).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MessageResponse> getMessage(@PathVariable Long id) {
        return ResponseEntity.ok(toResponse(messageService.getById(id)));
    }

    @GetMapping("/byIndex")
    public ResponseEntity<MessageResponse> getMessageByQueryParam(@RequestParam(name = "id", required = true) Long id) {
        return ResponseEntity.ok(toResponse(messageService.getById(id)));
    }

    @PostMapping()
    public ResponseEntity<MessageResponse> createMessage(@Valid @RequestBody CreateMessageRequest request) {
        MessageResponse created = toResponse(messageService.create(request.text(), request.authorId()));
        return ResponseEntity.created(URI.create("/api/messages/" + created.id())).body(created);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMessage(@PathVariable Long id) {
        messageService.delete(id);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateMessage(@PathVariable Long id, @Valid @RequestBody UpdateMessageRequest request) {
        messageService.update(id, request.text());
    }

    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateMessageText(@PathVariable Long id, @Valid @RequestBody UpdateMessageRequest request) {
        messageService.update(id, request.text());
    }

    private MessageResponse toResponse(Message message) {
        return new MessageResponse(message.getId(), message.getText());
    }
}
