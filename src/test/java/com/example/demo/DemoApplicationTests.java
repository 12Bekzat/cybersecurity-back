package com.example.demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DemoApplicationTests {

    @LocalServerPort
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Test
    void studentCanRegisterAndReadOwnProfile() throws Exception {
        String username = "kid" + UUID.randomUUID().toString().substring(0, 8);

        JsonNode registerJson = postJson(
            "/api/auth/register",
            """
                {
                  "username": "%s",
                  "password": "KidSafe123!",
                  "fullName": "Тестовый Ученик",
                  "age": 11,
                  "city": "Kyzylorda",
                  "gradeLevel": "5A"
                }
                """.formatted(username),
            null,
            200
        );

        String token = registerJson.get("token").asText();
        assertNotNull(token);
        assertEquals(username, registerJson.get("user").get("username").asText());

        JsonNode meJson = getJson("/api/auth/me", token, 200);
        assertEquals(username, meJson.get("username").asText());
        assertEquals("STUDENT", meJson.get("role").asText());
    }

    @Test
    void adminCanLoadBootstrapData() throws Exception {
        JsonNode loginJson = postJson(
            "/api/auth/login",
            """
                {
                  "username": "admin",
                  "password": "Admin123!"
                }
                """,
            null,
            200
        );

        String token = loginJson.get("token").asText();
        JsonNode bootstrapJson = getJson("/api/admin/bootstrap", token, 200);

        assertTrue(bootstrapJson.get("overview").get("totalCourses").asInt() >= 4);
        assertTrue(bootstrapJson.get("games").size() >= 1);
        assertFalse(bootstrapJson.get("users").isEmpty());
    }

    @Test
    void studentCanSubmitGameProgress() throws Exception {
        JsonNode loginJson = postJson(
            "/api/auth/login",
            """
                {
                  "username": "alina",
                  "password": "KidSafe123!"
                }
                """,
            null,
            200
        );

        String token = loginJson.get("token").asText();
        JsonNode gamesJson = getJson("/api/public/games", null, 200);
        long firstGameId = gamesJson.get(0).get("id").asLong();

        JsonNode resultJson = postJson(
            "/api/student/games/" + firstGameId + "/complete",
            """
                {
                  "score": 88
                }
                """,
            token,
            200
        );

        assertEquals(88, resultJson.get("bestScore").asInt());
        assertTrue(resultJson.get("completed").asBoolean());
    }

    @Test
    void preflightRequestAllowsFrontendOnAlternateLocalPort() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:" + port + "/api/auth/register"))
            .header(HttpHeaders.ORIGIN, "http://localhost:3001")
            .header("Access-Control-Request-Method", "POST")
            .header("Access-Control-Request-Headers", "content-type")
            .method("OPTIONS", HttpRequest.BodyPublishers.noBody())
            .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertTrue(response.statusCode() < 400, response.body());
        assertEquals("http://localhost:3001", response.headers().firstValue("access-control-allow-origin").orElse(null));
    }

    private JsonNode getJson(String path, String token, int expectedStatus) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:" + port + path))
            .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
            .GET();

        if (token != null) {
            builder.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }

        HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(expectedStatus, response.statusCode(), response.body());
        return objectMapper.readTree(response.body());
    }

    private JsonNode postJson(String path, String body, String token, int expectedStatus) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:" + port + path))
            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .POST(HttpRequest.BodyPublishers.ofString(body));

        if (token != null) {
            builder.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }

        HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(expectedStatus, response.statusCode(), response.body());
        return objectMapper.readTree(response.body());
    }
}
