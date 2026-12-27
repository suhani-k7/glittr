package com.quickdrop.quickdrop.common;

import org.springframework.security.oauth2.jwt.Jwt;

/** The logged-in user, read from the verified token. storeId is only set for store staff. */
public record CurrentUser(Long id, Role role, Long storeId) {

	public static CurrentUser from(Jwt jwt) {
		return new CurrentUser(
				Long.valueOf(jwt.getSubject()),
				Role.valueOf(jwt.getClaimAsString("role")),
				jwt.getClaim("storeId"));
	}
}
