package com.quickdrop.quickdrop.auth;

import com.quickdrop.quickdrop.common.Role;

public record UserResponse(Long id, String email, String fullName, Role role, Long storeId) {

	static UserResponse from(User user) {
		return new UserResponse(user.getId(), user.getEmail(), user.getFullName(), user.getRole(), user.getStoreId());
	}
}
