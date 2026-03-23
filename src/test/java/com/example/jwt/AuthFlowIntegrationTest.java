package com.example.jwt;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthFlowIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void loginProtectedLogoutAndReuseTokenFlowWorks() throws Exception {
        HttpHeaders loginHeaders = new HttpHeaders();
        loginHeaders.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<String> loginResponse = restTemplate.postForEntity(
                url("/login"),
                new HttpEntity<>("{\"username\":\"user123\",\"password\":\"password123\"}", loginHeaders),
                String.class
        );

        assertEquals(HttpStatus.OK, loginResponse.getStatusCode());

        JsonNode loginJson = objectMapper.readTree(loginResponse.getBody());
        String token = loginJson.path("token").asText();
        assertNotNull(token);
        assertFalse(token.isBlank());

        HttpHeaders authHeaders = new HttpHeaders();
        authHeaders.setBearerAuth(token);

        ResponseEntity<String> protectedResponse = restTemplate.exchange(
                url("/protected"),
                HttpMethod.GET,
                new HttpEntity<>(authHeaders),
                String.class
        );

        assertEquals(HttpStatus.OK, protectedResponse.getStatusCode());
        JsonNode protectedJson = objectMapper.readTree(protectedResponse.getBody());
        assertEquals("Access granted to protected route", protectedJson.path("message").asText());
        assertEquals("user123", protectedJson.path("username").asText());

        ResponseEntity<String> logoutResponse = restTemplate.exchange(
                url("/logout"),
                HttpMethod.POST,
                new HttpEntity<>(authHeaders),
                String.class
        );

        assertEquals(HttpStatus.OK, logoutResponse.getStatusCode());
        JsonNode logoutJson = objectMapper.readTree(logoutResponse.getBody());
        assertEquals("Logged out. Token invalidated.", logoutJson.path("message").asText());

        ResponseEntity<String> afterLogoutResponse = restTemplate.exchange(
                url("/protected"),
                HttpMethod.GET,
                new HttpEntity<>(authHeaders),
                String.class
        );

        assertEquals(HttpStatus.UNAUTHORIZED, afterLogoutResponse.getStatusCode());
        JsonNode afterLogoutJson = objectMapper.readTree(afterLogoutResponse.getBody());
        assertEquals("Token has been logged out", afterLogoutJson.path("error").asText());
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }
}
