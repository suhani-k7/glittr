package com.quickdrop.quickdrop.auth;

import com.quickdrop.quickdrop.common.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Used by admins. storeId is required for STORE_STAFF and must be left out for other roles. */
public record CreateUserRequest(
		@NotBlank @Email @Size(max = 255) String email,
		@NotNull @Size(min = 8, max = 72) String password,
		@NotBlank @Size(max = 100) String fullName,
		@NotNull Role role,
		Long storeId) {
}
