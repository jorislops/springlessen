package com.nhlstenden.ict.demoles1.controller;

import com.nhlstenden.ict.demoles1.mapper.AuthorMapperImpl;
import com.nhlstenden.ict.demoles1.exception.ResourceNotFoundException;
import com.nhlstenden.ict.demoles1.exception.PasswordMismatchException;
import com.nhlstenden.ict.demoles1.model.Author;
import com.nhlstenden.ict.demoles1.model.Message;
import com.nhlstenden.ict.demoles1.service.AuthorService;
import com.nhlstenden.ict.demoles1.service.MessageService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({AuthorController.class, MessageController.class})
@Import(AuthorMapperImpl.class)
class ControllerMappingTests {
    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AuthorService authorService;

    @MockitoBean
    private MessageService messageService;

    @Test
    void mapsAuthorsAndMessagesToResponses() throws Exception {
        Author author = new Author("Ada", "Lovelace", "secret");
        author.setId(7L);
        author.setMessages(List.of(new Message("Hello")));
        when(authorService.getAll()).thenReturn(List.of(author));
        when(messageService.getById(8L)).thenReturn(new Message(8L, "Hello"));

        mvc.perform(get("/api/authors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(7))
                .andExpect(jsonPath("$[0].name").value("Ada Lovelace"))
                .andExpect(jsonPath("$[0].messages[0].text").value("Hello"))
                .andExpect(jsonPath("$[0].password").doesNotExist());
        mvc.perform(get("/api/messages/8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(8))
                .andExpect(jsonPath("$.text").value("Hello"))
                .andExpect(jsonPath("$.author").doesNotExist());
    }

    @Test
    void mapsCreateAuthorAndRejectsMismatchedPasswords() throws Exception {
        when(authorService.create(any(Author.class), eq("secret"))).thenAnswer(invocation -> {
            Author author = invocation.getArgument(0);
            author.setId(7L);
            return author;
        });

        mvc.perform(post("/api/authors").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstname":"Ada","lastname":"Lovelace","password":"secret","passwordConfirm":"secret"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/authors/7"))
                .andExpect(jsonPath("$.firstname").value("Ada"))
                .andExpect(jsonPath("$.password").doesNotExist());

        ArgumentCaptor<Author> author = ArgumentCaptor.forClass(Author.class);
        verify(authorService).create(author.capture(), eq("secret"));
        assertThat(author.getValue().getPassword()).isEqualTo("secret");
    }

    @Test
    void rejectsMismatchedPasswordsReturnedByService() throws Exception {
        doThrow(new PasswordMismatchException())
                .when(authorService)
                .update(eq(7L), any(Author.class), eq("different"));

        mvc.perform(put("/api/authors/7").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstname":"Ada","lastname":"Lovelace","password":"secret","passwordConfirm":"different"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Password confirmation must match password"));
        verify(authorService).update(eq(7L), any(Author.class), eq("different"));
    }

    @Test
    void mapsAuthorUpdatesBeforeCallingService() throws Exception {
        mvc.perform(put("/api/authors/7").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstname":"Ada","lastname":"Lovelace","password":"secret","passwordConfirm":"secret"}
                                """))
                .andExpect(status().isNoContent());
        mvc.perform(patch("/api/authors/7").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullname":"Grace, Hopper"}
                                """))
                .andExpect(status().isNoContent());

        ArgumentCaptor<Author> values = ArgumentCaptor.forClass(Author.class);
        verify(authorService).update(eq(7L), values.capture(), eq("secret"));
        assertThat(values.getValue().getFirstname()).isEqualTo("Ada");
        assertThat(values.getValue().getLastname()).isEqualTo("Lovelace");
        assertThat(values.getValue().getPassword()).isEqualTo("secret");
        verify(authorService).updateName(eq(7L), values.capture());
        assertThat(values.getValue().getFirstname()).isEqualTo("Grace");
        assertThat(values.getValue().getLastname()).isEqualTo("Hopper");
    }

    @Test
    void mapsMessageRequestsAndCreatedResponse() throws Exception {
        when(messageService.create("Hello", 7L)).thenReturn(new Message(8L, "Hello"));

        mvc.perform(post("/api/messages").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":"Hello","authorId":7}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/messages/8"))
                .andExpect(jsonPath("$.text").value("Hello"));
        mvc.perform(patch("/api/messages/8").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":"Updated"}
                                """))
                .andExpect(status().isNoContent());
        verify(messageService).create("Hello", 7L);
        verify(messageService).update(8L, "Updated");
    }

    @Test
    void retainsValidationAndNotFoundResponses() throws Exception {
        when(messageService.getById(99L)).thenThrow(new ResourceNotFoundException("Message", 99L));

        mvc.perform(get("/api/messages/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        mvc.perform(post("/api/messages").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":"","authorId":7}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.text").exists());
    }
}
