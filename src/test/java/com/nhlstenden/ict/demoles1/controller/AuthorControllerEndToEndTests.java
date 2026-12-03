package com.nhlstenden.ict.demoles1.controller;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.nhlstenden.ict.demoles1.dto.AuthorResponse;
import com.nhlstenden.ict.demoles1.dto.AuthorWithMessagesResponse;
import com.nhlstenden.ict.demoles1.dto.CreateAuthorRequest;
import com.nhlstenden.ict.demoles1.dto.CreateMessageRequest;
import com.nhlstenden.ict.demoles1.dto.UpdateAuthorNameRequest;
import com.nhlstenden.ict.demoles1.dto.UpdateAuthorRequest;
import com.nhlstenden.ict.demoles1.repository.AuthorRepository;
import com.nhlstenden.ict.demoles1.repository.MessageRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.open-in-view=false"
})
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Testcontainers
class AuthorControllerEndToEndTests {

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

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private MessageRepository messageRepository;

    private final HttpClient client = HttpClient.newHttpClient();
    private final JsonMapper jsonMapper = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    @BeforeEach
    void clearDatabase() {
        messageRepository.deleteAll();
        authorRepository.deleteAll();
    }

    @AfterEach
    void closeClient() {
        client.close();
    }

    @Test
    void authorLifecycleThroughHttp() throws IOException, InterruptedException {
        HttpResponse<String> created = request("POST", "/api/authors",
                new CreateAuthorRequest("Ada", "Lovelace", "password", "password"));
        assertEquals(201, created.statusCode());
        AuthorResponse author = jsonMapper.readValue(created.body(), AuthorResponse.class);
        assertNotNull(author.id());
        long id = author.id();
        String path = "/api/authors/" + id;
        assertEquals(path, URI.create(created.headers().firstValue("location").orElseThrow()).getPath());
        assertEquals(new AuthorResponse(id, "Ada", "Lovelace"), author);

        assertAuthor(request("GET", path, null), id, "Ada", "Lovelace");
        assertAuthor(request("GET", "/api/authors/byIndex?id=" + id, null), id, "Ada", "Lovelace");

        HttpResponse<String> updated = request("PUT", path,
                new UpdateAuthorRequest("Grace", "Hopper", "new-password", "new-password"));
        assertEquals(204, updated.statusCode());
        assertAuthor(request("GET", path, null), id, "Grace", "Hopper");

        HttpResponse<String> patched = request("PATCH", path, new UpdateAuthorNameRequest("Katherine, Johnson"));
        assertEquals(204, patched.statusCode());
        assertAuthor(request("GET", path, null), id, "Katherine", "Johnson");

        assertEquals(204, request("DELETE", path, null).statusCode());
        HttpResponse<String> missing = request("GET", path, null);
        assertEquals(404, missing.statusCode());
        assertProblem(missing, "Resource not found", "RESOURCE_NOT_FOUND");
    }

    @Test
    void listAndSearchReturnAuthorsAndMessages() throws IOException, InterruptedException {
        HttpResponse<String> created = request("POST", "/api/authors",
                new CreateAuthorRequest("Ada", "Lovelace", "password", "password"));
        assertEquals(201, created.statusCode());
        AuthorResponse createdAuthor = jsonMapper.readValue(created.body(), AuthorResponse.class);
        assertNotNull(createdAuthor.id());
        long id = createdAuthor.id();
        HttpResponse<String> message = request("POST", "/api/messages",
                new CreateMessageRequest("Hello", id));
        assertEquals(201, message.statusCode());

        AuthorWithMessagesResponse expected = new AuthorWithMessagesResponse(
                id, "Ada Lovelace", List.of(new AuthorWithMessagesResponse.MessageResponse("Hello")));
        for (String path : new String[]{"/api/authors", "/api/authors/includeMessages",
                "/api/authors/byName?name=love", "/api/authors/byNameIncludeMessages?name=ADA"}) {
            HttpResponse<String> response = request("GET", path, null);
            assertEquals(200, response.statusCode());
            AuthorWithMessagesResponse[] authors =
                    jsonMapper.readValue(response.body(), AuthorWithMessagesResponse[].class);
            assertEquals(List.of(expected), List.of(authors));
        }
    }

    @Test
    void invalidRequestsReturnProblemDetailsWithoutCreatingAuthors() throws IOException, InterruptedException {
        HttpResponse<String> invalid = request("POST", "/api/authors",
                new CreateAuthorRequest("", "Lovelace", "password", "password"));
        assertEquals(400, invalid.statusCode());
        ProblemResponse invalidProblem = jsonMapper.readValue(invalid.body(), ProblemResponse.class);
        assertEquals(400, invalidProblem.status());
        assertEquals("Validation Failed", invalidProblem.title());
        assertTrue(invalidProblem.errors().containsKey("firstname"));
        assertTrue(invalid.headers().firstValue("content-type").orElseThrow().startsWith("application/problem+json"));

        HttpResponse<String> mismatch = request("POST", "/api/authors",
                new CreateAuthorRequest("Ada", "Lovelace", "password", "different"));
        assertEquals(400, mismatch.statusCode());
        assertProblem(mismatch, "Invalid password", "PASSWORD_MISMATCH");
        HttpResponse<String> authors = request("GET", "/api/authors", null);
        assertEquals(200, authors.statusCode());
        assertEquals(0, jsonMapper.readValue(authors.body(), AuthorWithMessagesResponse[].class).length);
    }

    private HttpResponse<String> request(String method, String path, Object body) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .timeout(Duration.ofSeconds(10));
        if (body == null) {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(jsonMapper.writeValueAsString(body)));
        }
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private void assertAuthor(HttpResponse<String> response, long id, String firstName, String lastName) {
        assertEquals(200, response.statusCode());
        AuthorResponse author = jsonMapper.readValue(response.body(), AuthorResponse.class);
        assertEquals(new AuthorResponse(id, firstName, lastName), author);
    }

    private void assertProblem(HttpResponse<String> response, String title, String code) {
        assertTrue(response.headers().firstValue("content-type").orElseThrow().startsWith("application/problem+json"));
        ProblemResponse problem = jsonMapper.readValue(response.body(), ProblemResponse.class);
        assertEquals(response.statusCode(), problem.status());
        assertEquals(title, problem.title());
        assertEquals(code, problem.code());
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ProblemResponse(int status, String title, String code, Map<String, List<String>> errors) {
    }
}
