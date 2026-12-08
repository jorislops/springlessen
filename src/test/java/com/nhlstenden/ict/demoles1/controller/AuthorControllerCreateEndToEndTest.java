package com.nhlstenden.ict.demoles1.controller;

import com.nhlstenden.ict.demoles1.dto.AuthorResponse;
import com.nhlstenden.ict.demoles1.dto.CreateAuthorRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.open-in-view=false"
})
@ActiveProfiles("test")
@Testcontainers
class AuthorControllerCreateEndToEndTest {

    @Container
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @LocalServerPort
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();
    private final JsonMapper jsonMapper = new JsonMapper();

    @Test
    @DisplayName("Scenario: when valid author details are supplied, then the author is created and can be requested")
    void whenValidAuthorDetailsAreSupplied_thenAuthorIsCreatedAndCanBeRequested()
            throws IOException, InterruptedException {
        // Given
        CreateAuthorRequest request =
                new CreateAuthorRequest("Ada", "Lovelace", "password", "password");

        // When
        HttpResponse<String> created = request("POST", "/api/authors", request);

        // Then
        assertEquals(201, created.statusCode());
        AuthorResponse createdAuthor = jsonMapper.readValue(created.body(), AuthorResponse.class);
        assertNotNull(createdAuthor.id());
        assertEquals(new AuthorResponse(createdAuthor.id(), "Ada", "Lovelace"), createdAuthor);

        // And when the created author is requested
        HttpResponse<String> requested = request("GET", "/api/authors/" + createdAuthor.id(), null);

        // Then
        assertEquals(200, requested.statusCode());
        assertEquals(createdAuthor, jsonMapper.readValue(requested.body(), AuthorResponse.class));
    }

    private HttpResponse<String> request(String method, String path, Object body)
            throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder(
                        URI.create("http://localhost:" + port + path))
                .timeout(Duration.ofSeconds(10));

        if (body == null) {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(
                            jsonMapper.writeValueAsString(body)));
        }

        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
}
