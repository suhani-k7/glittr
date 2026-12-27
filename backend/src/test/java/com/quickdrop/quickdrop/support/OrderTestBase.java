package com.quickdrop.quickdrop.support;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;

import com.quickdrop.quickdrop.catalog.StorePincode;
import com.quickdrop.quickdrop.catalog.StorePincodeRepository;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;

/** Helpers for tests that place orders. Every test gets its own store and pincode. */
public abstract class OrderTestBase extends IntegrationTest {

	@Autowired
	StorePincodeRepository pincodeRepository;

	protected Long store;
	protected String pincode;

	@BeforeEach
	void createStoreWithPincode() {
		store = createStore();
		do {
			pincode = String.valueOf(ThreadLocalRandom.current().nextInt(500_000, 1_000_000));
		} while (pincodeRepository.existsById(pincode));
		pincodeRepository.save(new StorePincode(pincode, store));
	}

	protected Map<String, Object> item(Long productId, int quantity) {
		return Map.of("productId", productId, "quantity", quantity);
	}

	@SafeVarargs
	protected final Response placeOrder(String token, String key, long expectedTotalPaise, Map<String, Object>... items) {
		Map<String, Object> body = Map.of("storeId", store, "pincode", pincode, "deliveryAddress", "Flat 1, Test Street",
				"expectedTotalPaise", expectedTotalPaise, "items", List.of(items));
		return send("POST", "/api/orders", token, body, "Idempotency-Key", key);
	}

	/** Runs all tasks at the same moment, each in its own thread, and returns their results. */
	protected <T> List<T> runTogether(List<Callable<T>> tasks) throws Exception {
		CountDownLatch start = new CountDownLatch(1);
		try (ExecutorService threads = Executors.newVirtualThreadPerTaskExecutor()) {
			List<Future<T>> futures = tasks.stream().map(task -> threads.submit(() -> {
				start.await();
				return task.call();
			})).toList();
			start.countDown();
			List<T> results = new ArrayList<>();
			for (Future<T> future : futures) {
				results.add(future.get());
			}
			return results;
		}
	}
}
