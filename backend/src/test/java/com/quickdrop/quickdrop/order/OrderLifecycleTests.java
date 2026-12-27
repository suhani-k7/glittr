package com.quickdrop.quickdrop.order;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

import com.quickdrop.quickdrop.common.Role;
import com.quickdrop.quickdrop.support.OrderTestBase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;

class OrderLifecycleTests extends OrderTestBase {

	Long product;
	String customer;
	String staff;
	String rider;
	long orderId;

	/** Every test starts with a PLACED order for 2 units, leaving 8 in stock. */
	@BeforeEach
	void placeAnOrder() {
		product = createProduct(1000);
		addStock(store, product, 10);
		customer = createUser(Role.CUSTOMER, null).token();
		staff = createUser(Role.STORE_STAFF, store).token();
		rider = createUser(Role.RIDER, null).token();
		orderId = placeOrder(customer, "key", 2000, item(product, 2)).body().get("id").asLong();
	}

	@Test
	void goesFromPlacedToDelivered() {
		assertStatus(pack(staff), "PACKED");
		assertThat(ids(get("/api/rider/deliveries/available", rider))).contains(orderId);

		assertStatus(delivery("claim", rider), "PACKED"); // claimed, but still in the store
		assertThat(ids(get("/api/rider/deliveries/available", rider))).doesNotContain(orderId);
		assertThat(ids(get("/api/rider/deliveries", rider))).containsExactly(orderId);

		assertStatus(delivery("pickup", rider), "OUT_FOR_DELIVERY");
		assertStatus(delivery("deliver", rider), "DELIVERED");
		assertStatus(get("/api/orders/" + orderId, customer), "DELIVERED");
		assertThat(stockOf(store, product)).isEqualTo(8);
	}

	@Test
	void rejectsSkippedAndRepeatedSteps() {
		assertThat(delivery("claim", rider).status()).isEqualTo(409); // not packed yet
		pack(staff);
		assertThat(pack(staff).status()).isEqualTo(409);
		delivery("claim", rider);
		assertThat(delivery("deliver", rider).status()).isEqualTo(409); // not picked up yet
		delivery("pickup", rider);
		assertThat(cancel(staff).status()).isEqualTo(409); // already on the way
		delivery("deliver", rider);
		assertThat(delivery("deliver", rider).status()).isEqualTo(409);
	}

	@Test
	void onlyOneRiderCanClaimAnOrder() throws Exception {
		pack(staff);
		List<Callable<Response>> claims = new ArrayList<>();
		for (int i = 0; i < 20; i++) {
			String token = createUser(Role.RIDER, null).token();
			claims.add(() -> delivery("claim", token));
		}

		List<Response> responses = runTogether(claims);

		assertThat(responses).filteredOn(response -> response.status() == 200).hasSize(1);
		assertThat(responses).filteredOn(response -> response.status() == 409).hasSize(19);
	}

	@Test
	void customerCanCancelOnlyBeforePacking() {
		assertStatus(cancel(customer), "CANCELLED");
		assertThat(stockOf(store, product)).isEqualTo(10);

		orderId = placeOrder(customer, "second", 1000, item(product, 1)).body().get("id").asLong();
		pack(staff);
		assertThat(cancel(customer).status()).isEqualTo(409);
		assertThat(stockOf(store, product)).isEqualTo(9);
	}

	@Test
	void staffAndAdminCanCancelAPackedOrder() {
		pack(staff);
		assertStatus(cancel(staff), "CANCELLED");

		orderId = placeOrder(customer, "second", 1000, item(product, 1)).body().get("id").asLong();
		pack(staff);
		assertStatus(cancel(createUser(Role.ADMIN, null).token()), "CANCELLED");
		assertThat(stockOf(store, product)).isEqualTo(10);
	}

	@Test
	void simultaneousCancelsRestoreStockOnce() throws Exception {
		List<Callable<Response>> cancels = new ArrayList<>();
		for (int i = 0; i < 20; i++) {
			cancels.add(() -> cancel(customer));
		}

		assertThat(runTogether(cancels)).filteredOn(response -> response.status() == 200).hasSize(1);
		assertThat(stockOf(store, product)).isEqualTo(10);
	}

	@Test
	void cancelAndPickupCannotBothSucceed() throws Exception {
		pack(staff);
		delivery("claim", rider);

		List<Response> responses = runTogether(List.of(() -> cancel(staff), () -> delivery("pickup", rider)));

		assertThat(responses).extracting(Response::status).containsExactlyInAnyOrder(200, 409);
		String status = get("/api/orders/" + orderId, customer).body().get("status").asString();
		assertThat(stockOf(store, product)).isEqualTo(status.equals("CANCELLED") ? 10 : 8);
	}

	@Test
	void eachRoleCanOnlyDoItsOwnSteps() {
		String otherStoreStaff = createUser(Role.STORE_STAFF, createStore()).token();
		String otherRider = createUser(Role.RIDER, null).token();

		assertThat(pack(customer).status()).isEqualTo(403);
		assertThat(pack(rider).status()).isEqualTo(403);
		assertThat(pack(otherStoreStaff).status()).isEqualTo(404);
		assertThat(cancel(otherStoreStaff).status()).isEqualTo(404);
		assertThat(ids(get("/api/staff/orders", otherStoreStaff))).isEmpty();
		assertThat(ids(get("/api/staff/orders", staff))).containsExactly(orderId);

		pack(staff);
		assertThat(delivery("claim", staff).status()).isEqualTo(403);
		delivery("claim", rider);
		assertThat(cancel(rider).status()).isEqualTo(403);
		assertThat(delivery("pickup", otherRider).status()).isEqualTo(404);
	}

	private Response pack(String token) {
		return post("/api/staff/orders/" + orderId + "/pack", token, null);
	}

	private Response cancel(String token) {
		return post("/api/orders/" + orderId + "/cancel", token, null);
	}

	private Response delivery(String action, String token) {
		return post("/api/rider/deliveries/" + orderId + "/" + action, token, null);
	}

	private void assertStatus(Response response, String expected) {
		assertThat(response.status()).isEqualTo(200);
		assertThat(response.body().get("status").asString()).isEqualTo(expected);
	}

	private List<Long> ids(Response response) {
		List<Long> ids = new ArrayList<>();
		for (JsonNode order : response.body()) {
			ids.add(order.get("id").asLong());
		}
		return ids;
	}
}
