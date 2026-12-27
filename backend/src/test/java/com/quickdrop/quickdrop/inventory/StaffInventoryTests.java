package com.quickdrop.quickdrop.inventory;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import com.quickdrop.quickdrop.common.Role;
import com.quickdrop.quickdrop.support.IntegrationTest;

import org.junit.jupiter.api.Test;

class StaffInventoryTests extends IntegrationTest {

	@Test
	void staffChangeStockOnlyInTheirOwnStore() {
		Long store = createStore();
		Long otherStore = createStore();
		Long product = createProduct(1000);
		addStock(otherStore, product, 5);
		String staff = createUser(Role.STORE_STAFF, store).token();
		String path = "/api/staff/inventory/" + product;

		// This store has never stocked the product, so its row is created on the way.
		assertThat(send("PATCH", path, staff, Map.of("change", 8)).body().get("stock").asInt()).isEqualTo(8);
		assertThat(send("PATCH", path, staff, Map.of("change", -3)).body().get("stock").asInt()).isEqualTo(5);
		assertThat(stockOf(otherStore, product)).isEqualTo(5);
	}

	@Test
	void stockCannotGoBelowZero() {
		Long store = createStore();
		Long product = createProduct(1000);
		addStock(store, product, 2);
		String staff = createUser(Role.STORE_STAFF, store).token();

		Response response = send("PATCH", "/api/staff/inventory/" + product, staff, Map.of("change", -3));

		assertThat(response.status()).isEqualTo(409);
		assertThat(stockOf(store, product)).isEqualTo(2);
	}

	@Test
	void customersCannotSeeOrChangeStaffInventory() {
		String customer = createUser(Role.CUSTOMER, null).token();

		assertThat(get("/api/staff/inventory", customer).status()).isEqualTo(403);
		assertThat(send("PATCH", "/api/staff/inventory/1", customer, Map.of("change", 1)).status()).isEqualTo(403);
	}
}
