/*
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * Sprint: 4 - Web Service API
 * File: SecurityConfig.java
 * Author: Brian Lawt (modified from instructor example)
 * Date: December 4, 2026
 *
 * Purpose:
 * Configures OAuth 2.0 JWT authentication using Google.
 * Validates token signatures, expiration, issuer and audience.
 * Provides stateless security for secured REST endpoints.
 */

package ca.hccis.squash.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    // Secured REST API configuration
    @Bean
    @Order(1)
    public SecurityFilterChain secureApiFilterChain(
            HttpSecurity http) throws Exception {

        http
                .securityMatcher("/apisecure/**")
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt -> {}));

        return http.build();
    }

    // Public website and REST API configuration
    @Bean
    @Order(2)
    public SecurityFilterChain publicFilterChain(
            HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll());

        return http.build();
    }

    // Google JWT decoder and token validation
    @Bean
    public JwtDecoder jwtDecoder(
            @Value("${autotrack.oauth.google.client-id}")
            String clientId) {

        // Verify signatures using Google's public keys
        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder
                .withJwkSetUri(
                        "https://www.googleapis.com/oauth2/v3/certs")
                .build();

        // Validate token expiration and timing
        OAuth2TokenValidator<Jwt> timestampValidator =
                new JwtTimestampValidator();

        // Validate Google as the token issuer
        OAuth2TokenValidator<Jwt> issuerValidator = jwt -> {

            String issuer = jwt.getClaimAsString("iss");

            if ("https://accounts.google.com".equals(issuer)
                    || "accounts.google.com".equals(issuer)) {

                return OAuth2TokenValidatorResult.success();
            }

            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error(
                            "invalid_token",
                            "The token issuer is not Google",
                            null));
        };

        // Validate that the token was issued for Auto Track
        OAuth2TokenValidator<Jwt> audienceValidator = jwt -> {

            if (jwt.getAudience() != null
                    && jwt.getAudience().contains(clientId)) {

                return OAuth2TokenValidatorResult.success();
            }

            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error(
                            "invalid_token",
                            "The token was not issued for Auto Track",
                            null));
        };

        // Combine all token validators
        OAuth2TokenValidator<Jwt> combinedValidator =
                new DelegatingOAuth2TokenValidator<>(
                        timestampValidator,
                        issuerValidator,
                        audienceValidator);

        jwtDecoder.setJwtValidator(combinedValidator);

        return jwtDecoder;
    }
}