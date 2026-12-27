package com.quickdrop.quickdrop.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import com.quickdrop.quickdrop.common.Role;
import com.quickdrop.quickdrop.support.IntegrationTest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

class AuthTests extends IntegrationTest {

	@Autowired
	UserRepository users;
	@Autowired
	JwtEncoder jwtEncoder;

	@Test
	void registersACustomerWithAHashedPasswordAndLogsIn() {
		String email = unique("new") + "@example.com";

		Response registered = post("/api/auth/register", null,
				Map.of("email", email.toUpperCase(), "password", "secret123", "fullName", "New User", "role", "ADMIN"));

		assertThat(registered.status()).isEqualTo(201);
		assertThat(registered.body().at("/user/role").asString()).isEqualTo("CUSTOMER"); // "role" is ignored
		assertThat(users.findByEmail(email).orElseThrow().getPasswordHash()).startsWith("$2").doesNotContain("secret123");

		Response login = post("/api/auth/login", null, Map.of("email", email, "password", "secret123"));
		assertThat(login.status()).isEqualTo(200);
		assertThat(login.body().get("token").asString()).isNotBlank();
	}

	@Test
	void rejectsWrongPasswordAndUnknownEmailWithTheSameError() {
		String email = unique("user") + "@example.com";
		post("/api/auth/register", null, Map.of("email", email, "password", "secret123", "fullName", "User"));

		Response wrongPassword = post("/api/auth/login", null, Map.of("email", email, "password", "wrong"));
		Response unknownEmail = post("/api/auth/login", null, Map.of("email", "nobody@example.com", "password", "wrong"));

		assertThat(wrongPassword.status()).isEqualTo(401);
		assertThat(wrongPassword.body()).isEqualTo(unknownEmail.body());
	}

	@Test
	void rejectsADuplicateEmail() {
		Map<String, String> request = Map.of(
				"email", unique("dup") + "@example.com", "password", "secret123", "fullName", "User");
		post("/api/auth/register", null, request);

		assertThat(post("/api/auth/register", null, request).status()).isEqualTo(409);
	}

	@Test
	void reportsEachInvalidField() {
		Response response = post("/api/auth/register", null,
				Map.of("email", "not-an-email", "password", "short", "fullName", ""));

		assertThat(response.status()).isEqualTo(400);
		assertThat(response.body().get("fields").propertyNames())
				.containsExactlyInAnyOrder("email", "password", "fullName");
	}

	@Test
	void adminEndpointsNeedTheAdminRole() {
		assertThat(get("/api/admin/users", null).status()).isEqualTo(401);
		assertThat(get("/api/admin/users", "not-a-token").status()).isEqualTo(401);
		for (Role role : new Role[] { Role.CUSTOMER, Role.RIDER }) {
			Response response = get("/api/admin/users", createUser(role, null).token());
			assertThat(response.status()).isEqualTo(403);
			assertThat(response.body().get("message").asString()).isNotBlank();
		}
		assertThat(get("/api/admin/users", createUser(Role.STORE_STAFF, 1L).token()).status()).isEqualTo(403);
		assertThat(get("/api/admin/users", createUser(Role.ADMIN, null).token()).status()).isEqualTo(200);
	}

	@Test
	void rejectsAnExpiredToken() {
		Instant now = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder().subject("1").claim("role", "ADMIN")
				.issuedAt(now.minus(Duration.ofHours(2))).expiresAt(now.minus(Duration.ofHours(1))).build();
		String expired = jwtEncoder.encode(
				JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();

		assertThat(get("/api/admin/users", expired).status()).isEqualTo(401);
	}

	@Test
	void adminCreatesStaffOnlyWithAStore() {
		String admin = createUser(Role.ADMIN, null).token();
		Map<String, Object> staff = Map.of("email", unique("staff") + "@example.com", "password", "secret123",
				"fullName", "Staff", "role", "STORE_STAFF");

		assertThat(post("/api/admin/users", admin, staff).status()).isEqualTo(400);

		Map<String, Object> withStore = new HashMap<>(staff);
		withStore.put("storeId", 1);
		Response created = post("/api/admin/users", admin, withStore);
		assertThat(created.status()).isEqualTo(201);
		assertThat(created.body().get("storeId").asLong()).isEqualTo(1);
	}

	@Test
	void refusesToStartWithoutAStrongSecret() {
		assertThatThrownBy(() -> new JwtProperties("", Duration.ofHours(24)))
				.hasMessageContaining("JWT_SECRET");
	}
}
