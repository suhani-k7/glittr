package com.quickdrop.quickdrop.auth;

public record AuthResponse(String token, UserResponse user) {
}
