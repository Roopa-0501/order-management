package com.roopa.order_management.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
@ActiveProfiles("test")
class OrderManagementPostgresIT {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void registerLoginCreateAndPersistOrder() {

        String username = "test_" +
                UUID.randomUUID().toString().substring(0, 8);

        String baseUrl = "http://localhost:" + port;

        // 1. Register user

        Map<String, String> registerRequest = Map.of(
                "name", username,
                "password", "password123"
        );

        ResponseEntity<Map> registerResponse =
                restTemplate.postForEntity(
                        baseUrl + "/api/auth/register",
                        registerRequest,
                        Map.class
                );

        assertTrue(registerResponse.getStatusCode().is2xxSuccessful());

        // 2. Login

        ResponseEntity<Map> loginResponse =
                restTemplate.postForEntity(
                        baseUrl + "/api/auth/login",
                        registerRequest,
                        Map.class
                );

        assertTrue(loginResponse.getStatusCode().is2xxSuccessful());

        String token = (String) loginResponse.getBody().get("token");

        assertNotNull(token);

        // 3. Create order

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> orderRequest = Map.of(
                "productName", "Integration-Test-Laptop",
                "quantity", 2
        );

        HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(orderRequest, headers);

        ResponseEntity<Map> orderResponse =
                restTemplate.postForEntity(
                        baseUrl + "/api/orders",
                        request,
                        Map.class
                );

        assertEquals(HttpStatus.CREATED, orderResponse.getStatusCode());

        // 4. Verify actual PostgreSQL persistence

        Integer count = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM orders o
                JOIN users u ON o.user_id = u.id
                WHERE u.name = ?
                  AND o.product_name = ?
                """,
                Integer.class,
                username,
                "Integration-Test-Laptop"
        );

        assertEquals(1, count);

        System.out.println("PostgreSQL integration test passed!");
    }
}
