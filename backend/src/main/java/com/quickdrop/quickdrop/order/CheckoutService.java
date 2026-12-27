package com.quickdrop.quickdrop.order;

import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.quickdrop.quickdrop.catalog.ProductResponse;
import com.quickdrop.quickdrop.catalog.ProductService;
import com.quickdrop.quickdrop.catalog.StoreService;
import com.quickdrop.quickdrop.common.ApiException;
import com.quickdrop.quickdrop.inventory.InventoryService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class CheckoutService {

	/** created is false when the idempotency key was already used and this is the earlier order. */
	public record Result(OrderResponse order, boolean created) {
	}

	private final OrderRepository orders;
	private final ProductService products;
	private final StoreService stores;
	private final InventoryService inventory;
	private final TransactionTemplate transaction;

	public CheckoutService(OrderRepository orders, ProductService products, StoreService stores,
			InventoryService inventory, TransactionTemplate transaction) {
		this.orders = orders;
		this.products = products;
		this.stores = stores;
		this.inventory = inventory;
		this.transaction = transaction;
	}

	/**
	 * Not @Transactional itself: if two requests with the same key arrive together, one of them
	 * fails on the unique constraint. Its transaction must be over before we can read the other's order.
	 */
	public Result placeOrder(Long customerId, String idempotencyKey, PlaceOrderRequest request) {
		Optional<Result> earlier = findEarlier(customerId, idempotencyKey);
		if (earlier.isPresent()) {
			return earlier.get();
		}
		try {
			OrderResponse order = transaction.execute(status -> createOrder(customerId, idempotencyKey, request));
			return new Result(order, true);
		} catch (DataIntegrityViolationException e) {
			return findEarlier(customerId, idempotencyKey).orElseThrow(() -> e);
		}
	}

	private Optional<Result> findEarlier(Long customerId, String idempotencyKey) {
		return orders.findByCustomerIdAndIdempotencyKey(customerId, idempotencyKey)
				.map(order -> new Result(OrderResponse.from(order), false));
	}

	/** Runs in one transaction: any exception undoes the order and every stock change. */
	private OrderResponse createOrder(Long customerId, String idempotencyKey, PlaceOrderRequest request) {
		if (!stores.serves(request.storeId(), request.pincode())) {
			throw ApiException.conflict("This store does not deliver to " + request.pincode());
		}
		SortedMap<Long, Integer> quantities = quantitiesByProduct(request);
		Map<Long, ProductResponse> productsById = products.findByIds(quantities.keySet()).stream()
				.collect(Collectors.toMap(ProductResponse::id, Function.identity()));

		Order order = new Order(customerId, request.storeId(), request.pincode(), request.deliveryAddress().trim(),
				idempotencyKey);
		quantities.forEach((productId, quantity) -> {
			ProductResponse product = productsById.get(productId);
			if (product == null) {
				throw ApiException.notFound("Product " + productId + " not found");
			}
			if (!product.active()) {
				throw ApiException.conflict(product.name() + " is no longer available");
			}
			order.addItem(productId, product.name(), product.pricePaise(), quantity);
		});
		if (order.getTotalPaise() != request.expectedTotalPaise()) {
			throw ApiException.conflict("Prices have changed. Please review your cart and try again");
		}

		// Save the order before touching stock. A second request with the same key then waits here
		// and fails on the unique constraint, instead of wrongly reporting "not enough stock".
		orders.saveAndFlush(order);

		quantities.forEach((productId, quantity) -> {
			if (!inventory.deduct(request.storeId(), productId, quantity)) {
				throw ApiException.conflict("Not enough stock for " + productsById.get(productId).name());
			}
		});
		return OrderResponse.from(order);
	}

	/**
	 * Sorted by product id so every checkout locks stock rows in the same order. Otherwise two
	 * carts holding the same items in opposite order could wait for each other forever (deadlock).
	 */
	private SortedMap<Long, Integer> quantitiesByProduct(PlaceOrderRequest request) {
		SortedMap<Long, Integer> quantities = new TreeMap<>();
		for (PlaceOrderRequest.Item item : request.items()) {
			if (quantities.put(item.productId(), item.quantity()) != null) {
				throw ApiException.badRequest("Product " + item.productId() + " is listed more than once");
			}
		}
		return quantities;
	}
}
