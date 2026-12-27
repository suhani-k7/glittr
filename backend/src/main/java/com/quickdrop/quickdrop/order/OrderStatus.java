package com.quickdrop.quickdrop.order;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/** The order state machine. This is the only place that says which status changes are allowed. */
public enum OrderStatus {
	PLACED, PACKED, OUT_FOR_DELIVERY, DELIVERED, CANCELLED;

	public Set<OrderStatus> next() {
		return switch (this) {
			case PLACED -> Set.of(PACKED, CANCELLED);
			case PACKED -> Set.of(OUT_FOR_DELIVERY, CANCELLED);
			case OUT_FOR_DELIVERY -> Set.of(DELIVERED);
			case DELIVERED, CANCELLED -> Set.of();
		};
	}

	/** Every status an order may be in just before it moves to the target. */
	public static Set<OrderStatus> allowedBefore(OrderStatus target) {
		return Arrays.stream(values()).filter(status -> status.next().contains(target)).collect(Collectors.toSet());
	}
}
