package com.quickdrop.quickdrop.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import com.quickdrop.quickdrop.common.Role;
import com.quickdrop.quickdrop.support.IntegrationTest;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;

class CatalogTests extends IntegrationTest {

	@Test
	void findsTheStoreForAPincodeWithoutLogin() {
		Response response = get("/api/stores?pincode=122001", null);

		assertThat(response.status()).isEqualTo(200);
		assertThat(response.body().get("name").asString()).isEqualTo("QuickDrop Sector 14");
	}

	@Test
	void explainsUnknownAndInvalidPincodes() {
		assertThat(get("/api/stores?pincode=560001", null).status()).isEqualTo(404);
		assertThat(get("/api/stores", null).status()).isEqualTo(400);

		Response invalid = get("/api/stores?pincode=12ab", null);
		assertThat(invalid.status()).isEqualTo(400);
		assertThat(invalid.body().get("message").asString()).isEqualTo("Pincode must be 6 digits");
	}

	@Test
	void listsActiveProductsWithThatStoresStock() {
		Long store = createStore();
		Long otherStore = createStore();
		Long product = createProduct(5000);
		addStock(store, product, 7);
		addStock(otherStore, product, 3);

		JsonNode listed = findById(get("/api/stores/" + store + "/products", null).body(), product);
		assertThat(listed.get("stock").asInt()).isEqualTo(7);
		assertThat(listed.get("pricePaise").asLong()).isEqualTo(5000);

		String admin = createUser(Role.ADMIN, null).token();
		send("PUT", "/api/admin/products/" + product, admin, Map.of("name", unique("Hidden"), "description", "d",
				"category", "c", "pricePaise", 5000, "active", false));
		assertThat(findById(get("/api/stores/" + store + "/products", null).body(), product)).isNull();

		assertThat(get("/api/stores/999999/products", null).status()).isEqualTo(404);
	}

	@Test
	void adminAddsProducts() {
		String admin = createUser(Role.ADMIN, null).token();
		Map<String, Object> product = Map.of("name", unique("Clip"), "description", "Shiny", "category", "Star clips",
				"pricePaise", 9900);

		Response created = post("/api/admin/products", admin, product);
		assertThat(created.status()).isEqualTo(201);
		assertThat(created.body().get("active").asBoolean()).isTrue();
		assertThat(post("/api/admin/products", admin, product).status()).isEqualTo(409);

		Response negativePrice = post("/api/admin/products", admin, Map.of("name", unique("Bad"), "description", "d",
				"category", "c", "pricePaise", -1));
		assertThat(negativePrice.status()).isEqualTo(400);
		assertThat(negativePrice.body().get("fields").has("pricePaise")).isTrue();

		String customer = createUser(Role.CUSTOMER, null).token();
		assertThat(post("/api/admin/products", customer, product).status()).isEqualTo(403);
	}

	@Test
	void adminAddsAStoreAndMovesAPincodeToIt() {
		String admin = createUser(Role.ADMIN, null).token();
		Long first = post("/api/admin/stores", admin, Map.of("name", unique("A"), "address", "x")).body().get("id").asLong();
		Long second = post("/api/admin/stores", admin, Map.of("name", unique("B"), "address", "y")).body().get("id").asLong();

		send("PUT", "/api/admin/stores/" + first + "/pincodes/400001", admin, null);
		assertThat(get("/api/stores?pincode=400001", null).body().get("id").asLong()).isEqualTo(first);

		send("PUT", "/api/admin/stores/" + second + "/pincodes/400001", admin, null);
		assertThat(get("/api/stores?pincode=400001", null).body().get("id").asLong()).isEqualTo(second);

		assertThat(send("DELETE", "/api/admin/stores/" + second + "/pincodes/400001", admin, null).status()).isEqualTo(204);
		assertThat(get("/api/stores?pincode=400001", null).status()).isEqualTo(404);
		assertThat(send("PUT", "/api/admin/stores/" + first + "/pincodes/12", admin, null).status()).isEqualTo(400);
	}

	private JsonNode findById(JsonNode products, Long id) {
		for (JsonNode product : products) {
			if (product.get("id").asLong() == id) {
				return product;
			}
		}
		return null;
	}
}
