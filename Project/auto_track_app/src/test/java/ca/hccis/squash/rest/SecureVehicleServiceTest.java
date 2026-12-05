/*
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * Sprint: 4 - Web Service API
 * File: SecureVehicleServiceTest.java
 * Author: Brian Lawt
 * Date: December 3, 2026
 *
 * Purpose:
 * Tests authentication and HTTP response codes for the
 * secured vehicle REST service using OAuth 2.0 JWT.
 */

package ca.hccis.squash.rest;

import ca.hccis.squash.repositories.VehicleRepository;
import ca.hccis.squash.security.SecurityConfig;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringJUnitWebConfig(SecureVehicleServiceTest.TestConfig.class)
class SecureVehicleServiceTest {

    private static final String URL =
            "/apisecure/v1/vehicles";

    @Configuration
    @EnableWebMvc
    @Import({SecurityConfig.class, SecureVehicleService.class})
    static class TestConfig {
    }

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private VehicleRepository repo;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    // Test 1: Missing JWT should return HTTP 401
    @Test
    void testMissingJwt() throws Exception {

        mockMvc.perform(get(URL))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(repo);
    }

    // Test 2: Invalid JWT should return HTTP 401
    @Test
    void testInvalidJwt() throws Exception {

        when(jwtDecoder.decode("invalid-token"))
                .thenThrow(new BadJwtException("Invalid JWT"));

        mockMvc.perform(get(URL)
                        .header("Authorization",
                                "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(repo);
    }

    // Test 3: Accepted JWT should return HTTP 200
    @Test
    void testValidJwt() throws Exception {

        Jwt jwt = Jwt.withTokenValue("valid-test-token")
                .header("alg", "RS256")
                .subject("test-user")
                .claim("email", "test@example.com")
                .build();

        when(jwtDecoder.decode("valid-test-token"))
                .thenReturn(jwt);

        when(repo.findAll()).thenReturn(List.of());

        mockMvc.perform(get(URL)
                        .header("Authorization",
                                "Bearer valid-test-token"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(repo).findAll();
    }
}