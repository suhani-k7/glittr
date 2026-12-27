package com.glittr.glittr.auth;

public record AuthResponse(String token, UserResponse user) {
}
