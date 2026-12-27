package com.quickdrop.quickdrop.auth;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("quickdrop.jwt")
public record JwtProperties(String secret, Duration ttl) {

	public JwtProperties {
		// HS256 needs a key of at least 256 bits (32 bytes).
		if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
			throw new IllegalArgumentException(
					"Set JWT_SECRET to at least 32 characters, or run with the \"dev\" profile locally");
		}
	}

	SecretKey key() {
		return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
	}
}
