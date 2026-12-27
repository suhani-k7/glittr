package com.quickdrop.quickdrop.order;

import java.time.Instant;
import java.util.List;

public record OrderResponse(Long id, OrderStatus status, Long storeId, Long riderId, long totalPaise, String pincode,
		String deliveryAddress, Instant createdAt, Instant updatedAt, List<Item> items) {

	public record Item(Long productId, String productName, long unitPricePaise, int quantity) {
	}

	static OrderResponse from(Order order) {
		List<Item> items = order.getItems().stream()
				.map(item -> new Item(item.getProductId(), item.getProductName(), item.getUnitPricePaise(),
						item.getQuantity()))
				.toList();
		return new OrderResponse(order.getId(), order.getStatus(), order.getStoreId(), order.getRiderId(),
				order.getTotalPaise(), order.getPincode(), order.getDeliveryAddress(), order.getCreatedAt(),
				order.getUpdatedAt(), items);
	}
}
