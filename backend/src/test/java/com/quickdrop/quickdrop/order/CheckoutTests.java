package com.quickdrop.quickdrop.order;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;

import com.quickdrop.quickdrop.common.Role;
import com.quickdrop.quickdrop.support.OrderTestBase;

import org.junit.jupiter.api.Test;

class CheckoutTests extends OrderTestBase {

	@Test
	void placesAnOrderAndDeductsStock() {
		Long clips = createProduct(1500);
		Long gems = createProduct(2000);
		addStock(store, clips, 5);
		addStock(store, gems, 5);
		String customer = createUser(Role.CUSTOMER, null).token();

		Response response = placeOrder(customer, "key", 5000, item(clips, 2), item(gems, 1));

		assertThat(response.status()).isEqualTo(201);
		assertThat(response.body().get("status").asString()).isEqualTo("PLACED");
		assertThat(response.body().get("totalPaise").asLong()).isEqualTo(5000);
		assertThat(stockOf(store, clips)).isEqualTo(3);
		assertThat(stockOf(store, gems)).isEqualTo(4);
	}

	@Test
	void hundredConcurrentRequestsForTenItemsSellExactlyTen() throws Exception {
		Long product = createProduct(1000);
		addStock(store, product, 10);
		List<Callable<Response>> requests = new ArrayList<>();
		for (int i = 0; i < 100; i++) {
			String customer = createUser(Role.CUSTOMER, null).token();
			requests.add(() -> placeOrder(customer, "key", 1000, item(product, 1)));
		}

		List<Integer> statuses = runTogether(requests).stream().map(Response::status).toList();

		assertThat(statuses).filteredOn(status -> status == 201).hasSize(10);
		assertThat(statuses).filteredOn(status -> status == 409).hasSize(90);
		assertThat(stockOf(store, product)).isZero();
	}

	@Test
	void repeatingAKeyReturnsTheSameOrder() {
		Long product = createProduct(1000);
		addStock(store, product, 5);
		String customer = createUser(Role.CUSTOMER, null).token();

		Response first = placeOrder(customer, "same", 1000, item(product, 1));
		Response second = placeOrder(customer, "same", 1000, item(product, 1));

		assertThat(first.status()).isEqualTo(201);
		assertThat(second.status()).isEqualTo(200);
		assertThat(second.body().get("id")).isEqualTo(first.body().get("id"));
		assertThat(stockOf(store, product)).isEqualTo(4);
	}

	@Test
	void sameKeySentTwentyTimesAtOnceCreatesOneOrder() throws Exception {
		Long product = createProduct(1000);
		addStock(store, product, 1); // the last unit: a duplicate must not see "not enough stock"
		String customer = createUser(Role.CUSTOMER, null).token();
		List<Callable<Response>> requests = new ArrayList<>();
		for (int i = 0; i < 20; i++) {
			requests.add(() -> placeOrder(customer, "same", 1000, item(product, 1)));
		}

		List<Response> responses = runTogether(requests);

		assertThat(responses).extracting(Response::status).containsOnly(200, 201);
		assertThat(responses).filteredOn(response -> response.status() == 201).hasSize(1);
		Set<Long> orderIds = new HashSet<>();
		responses.forEach(response -> orderIds.add(response.body().get("id").asLong()));
		assertThat(orderIds).hasSize(1);
		assertThat(stockOf(store, product)).isZero();
	}

	@Test
	void differentCustomersCanUseTheSameKey() {
		Long product = createProduct(1000);
		addStock(store, product, 5);

		Response first = placeOrder(createUser(Role.CUSTOMER, null).token(), "same", 1000, item(product, 1));
		Response second = placeOrder(createUser(Role.CUSTOMER, null).token(), "same", 1000, item(product, 1));

		assertThat(second.status()).isEqualTo(201);
		assertThat(second.body().get("id")).isNotEqualTo(first.body().get("id"));
	}

	@Test
	void oneShortItemFailsTheWholeOrderAndIsNamed() {
		Long available = createProduct(1000);
		Long soldOut = createProduct(1000);
		addStock(store, available, 5);
		addStock(store, soldOut, 0);
		String customer = createUser(Role.CUSTOMER, null).token();
		String soldOutName = productName(soldOut);

		Response response = placeOrder(customer, "key", 2000, item(available, 1), item(soldOut, 1));

		assertThat(response.status()).isEqualTo(409);
		assertThat(response.body().get("message").asString()).isEqualTo("Not enough stock for " + soldOutName);
		assertThat(stockOf(store, available)).isEqualTo(5);
		assertThat(get("/api/orders", customer).body()).isEmpty();
	}

	@Test
	void cartsWithItemsInOppositeOrderDoNotDeadlock() throws Exception {
		Long a = createProduct(1000);
		Long b = createProduct(1000);
		addStock(store, a, 100);
		addStock(store, b, 100);
		List<Callable<Response>> requests = new ArrayList<>();
		for (int i = 0; i < 40; i++) {
			String customer = createUser(Role.CUSTOMER, null).token();
			boolean aFirst = i % 2 == 0;
			requests.add(() -> aFirst
					? placeOrder(customer, "key", 2000, item(a, 1), item(b, 1))
					: placeOrder(customer, "key", 2000, item(b, 1), item(a, 1)));
		}

		assertThat(runTogether(requests)).extracting(Response::status).containsOnly(201);
		assertThat(stockOf(store, a)).isEqualTo(60);
		assertThat(stockOf(store, b)).isEqualTo(60);
	}

	@Test
	void rejectsAnOutdatedTotal() {
		Long product = createProduct(1000);
		addStock(store, product, 5);

		Response response = placeOrder(createUser(Role.CUSTOMER, null).token(), "key", 900, item(product, 1));

		assertThat(response.status()).isEqualTo(409);
		assertThat(stockOf(store, product)).isEqualTo(5);
	}

	@Test
	void rejectsBadRequests() {
		Long product = createProduct(1000);
		addStock(store, product, 5);
		String customer = createUser(Role.CUSTOMER, null).token();

		assertThat(placeOrder(customer, "key", 0, item(product, 0)).status()).isEqualTo(400);
		assertThat(placeOrder(customer, "key", 0).status()).isEqualTo(400);
		assertThat(placeOrder(customer, "key", 2000, item(product, 1), item(product, 1)).status()).isEqualTo(400);
		assertThat(placeOrder(customer, " ", 1000, item(product, 1)).status()).isEqualTo(400);
		assertThat(placeOrder(customer, "key", 1000, item(999_999L, 1)).status()).isEqualTo(404);

		Map<String, Object> wrongPincode = Map.of("storeId", store, "pincode", "122001", "deliveryAddress", "x",
				"expectedTotalPaise", 1000, "items", List.of(item(product, 1)));
		assertThat(send("POST", "/api/orders", customer, wrongPincode, "Idempotency-Key", "key").status()).isEqualTo(409);
		assertThat(post("/api/orders", customer, wrongPincode).status()).isEqualTo(400); // no key
	}

	@Test
	void onlyCustomersCanOrderAndOnlySeeTheirOwn() {
		Long product = createProduct(1000);
		addStock(store, product, 5);
		String customer = createUser(Role.CUSTOMER, null).token();
		long orderId = placeOrder(customer, "key", 1000, item(product, 1)).body().get("id").asLong();

		assertThat(get("/api/orders/" + orderId, customer).status()).isEqualTo(200);
		assertThat(get("/api/orders/" + orderId, createUser(Role.CUSTOMER, null).token()).status()).isEqualTo(404);
		assertThat(placeOrder(null, "key", 1000, item(product, 1)).status()).isEqualTo(401);
		assertThat(placeOrder(createUser(Role.RIDER, null).token(), "key", 1000, item(product, 1)).status()).isEqualTo(403);
	}
}
