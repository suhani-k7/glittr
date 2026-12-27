package com.quickdrop.quickdrop.support;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

import com.quickdrop.quickdrop.auth.TokenService;
import com.quickdrop.quickdrop.auth.User;
import com.quickdrop.quickdrop.auth.UserRepository;
import com.quickdrop.quickdrop.catalog.Product;
import com.quickdrop.quickdrop.catalog.ProductRepository;
import com.quickdrop.quickdrop.catalog.Store;
import com.quickdrop.quickdrop.catalog.StoreRepository;
import com.quickdrop.quickdrop.common.Role;
import com.quickdrop.quickdrop.inventory.Inventory;
import com.quickdrop.quickdrop.inventory.InventoryRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Base class: runs the whole app on a random port against the quickdrop_test database
 * and sends it real HTTP requests. Tests share one database, so each test creates its
 * own users, stores and products.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(CleanDatabaseConfig.class)
public abstract class IntegrationTest {

	/** status = HTTP status code, body = parsed JSON. */
	public record Response(int status, JsonNode body) {
	}

	public record TestUser(Long id, String token) {
	}

	private static final HttpClient HTTP = HttpClient.newHttpClient();
	private static final JsonMapper JSON = JsonMapper.builder().build();

	@LocalServerPort
	int port;
	@Autowired
	UserRepository userRepository;
	@Autowired
	StoreRepository storeRepository;
	@Autowired
	ProductRepository productRepository;
	@Autowired
	InventoryRepository inventoryRepository;
	@Autowired
	TokenService tokenService;

	protected Response get(String path, String token) {
		return send("GET", path, token, null);
	}

	protected Response post(String path, String token, Object body) {
		return send("POST", path, token, body);
	}

	/** token and body may be null. Extra headers are given as name, value, name, value... */
	protected Response send(String method, String path, String token, Object body, String... headers) {
		HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
				.header("Content-Type", "application/json")
				.method(method, body == null ? HttpRequest.BodyPublishers.noBody()
						: HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body)));
		if (token != null) {
			request.header("Authorization", "Bearer " + token);
		}
		if (headers.length > 0) {
			request.headers(headers);
		}
		try {
			HttpResponse<String> response = HTTP.send(request.build(), HttpResponse.BodyHandlers.ofString());
			return new Response(response.statusCode(), JSON.readTree(response.body()));
		} catch (IOException e) {
			throw new IllegalStateException(e);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException(e);
		}
	}

	/** Creates a user directly, skipping the slow password hashing. */
	protected TestUser createUser(Role role, Long storeId) {
		User user = userRepository.save(new User(unique("user") + "@example.com", "unused", "Test User", role, storeId));
		return new TestUser(user.getId(), tokenService.createToken(user));
	}

	protected Long createStore() {
		return storeRepository.save(new Store(unique("Store"), "Test address")).getId();
	}

	protected Long createProduct(long pricePaise) {
		return productRepository.save(new Product(unique("Product"), "Test", "Test", pricePaise, true)).getId();
	}

	protected void addStock(Long storeId, Long productId, int quantity) {
		inventoryRepository.save(new Inventory(storeId, productId, quantity));
	}

	protected int stockOf(Long storeId, Long productId) {
		return inventoryRepository.findByStoreIdAndProductId(storeId, productId).orElseThrow().getQuantity();
	}

	protected String productName(Long productId) {
		return productRepository.findById(productId).orElseThrow().getName();
	}

	protected static String unique(String prefix) {
		return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
	}
}
