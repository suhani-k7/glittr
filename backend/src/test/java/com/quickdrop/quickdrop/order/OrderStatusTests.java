package com.quickdrop.quickdrop.order;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class OrderStatusTests {

	@Test
	void allowsOnlyTheDocumentedSteps() {
		assertThat(OrderStatus.allowedBefore(OrderStatus.PLACED)).isEmpty();
		assertThat(OrderStatus.allowedBefore(OrderStatus.PACKED)).containsOnly(OrderStatus.PLACED);
		assertThat(OrderStatus.allowedBefore(OrderStatus.OUT_FOR_DELIVERY)).containsOnly(OrderStatus.PACKED);
		assertThat(OrderStatus.allowedBefore(OrderStatus.DELIVERED)).containsOnly(OrderStatus.OUT_FOR_DELIVERY);
		assertThat(OrderStatus.allowedBefore(OrderStatus.CANCELLED))
				.containsOnly(OrderStatus.PLACED, OrderStatus.PACKED);
	}
}
