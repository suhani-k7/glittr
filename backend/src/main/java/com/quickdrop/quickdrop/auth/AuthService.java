package com.quickdrop.quickdrop.auth;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import com.quickdrop.quickdrop.catalog.StoreService;
import com.quickdrop.quickdrop.common.ApiException;
import com.quickdrop.quickdrop.common.Role;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

	private static final int BCRYPT_MAX_BYTES = 72;

	private final UserRepository users;
	private final PasswordEncoder passwordEncoder;
	private final TokenService tokens;
	private final StoreService stores;

	public AuthService(UserRepository users, PasswordEncoder passwordEncoder, TokenService tokens,
			StoreService stores) {
		this.users = users;
		this.passwordEncoder = passwordEncoder;
		this.tokens = tokens;
		this.stores = stores;
	}

	/** Public sign-up always creates a CUSTOMER. */
	public AuthResponse register(RegisterRequest request) {
		User user = save(request.email(), request.password(), request.fullName(), Role.CUSTOMER, null);
		return new AuthResponse(tokens.createToken(user), UserResponse.from(user));
	}

	public AuthResponse login(LoginRequest request) {
		// Same error for an unknown email and a wrong password, so nobody can probe which emails exist.
		User user = users.findByEmail(normalise(request.email()))
				.filter(found -> passwordEncoder.matches(request.password(), found.getPasswordHash()))
				.orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
		return new AuthResponse(tokens.createToken(user), UserResponse.from(user));
	}

	public UserResponse createUser(CreateUserRequest request) {
		if ((request.role() == Role.STORE_STAFF) != (request.storeId() != null)) {
			throw ApiException.badRequest("storeId is required for STORE_STAFF and not allowed for other roles");
		}
		if (request.storeId() != null) {
			stores.requireStore(request.storeId());
		}
		return UserResponse.from(save(request.email(), request.password(), request.fullName(),
				request.role(), request.storeId()));
	}

	public List<UserResponse> listUsers() {
		return users.findAll(Sort.by("id")).stream().map(UserResponse::from).toList();
	}

	private User save(String email, String password, String fullName, Role role, Long storeId) {
		// @Size counts characters, but BCrypt's limit is in bytes (an emoji is 4 bytes).
		if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
			throw ApiException.badRequest("Password is too long");
		}
		String normalisedEmail = normalise(email);
		if (users.existsByEmail(normalisedEmail)) {
			throw ApiException.conflict("An account with this email already exists");
		}
		return users.save(new User(normalisedEmail, passwordEncoder.encode(password), fullName.trim(), role, storeId));
	}

	private String normalise(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}
}
