package com.flagship.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "flagship.jwt")
public record JwtProperties(String secret, Duration expiration) {}