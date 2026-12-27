package com.quickdrop.quickdrop.order;

import java.util.List;

import com.quickdrop.quickdrop.common.ApiException;
import com.quickdrop.quickdrop.common.CurrentUser;

import org.springframework.stereotype.Service;

@Service
public class OrderService {

	private final OrderRepository orders;

	public OrderService(OrderRepository orders) {
		this.orders = orders;
	}

	public List<OrderResponse> listForCustomer(Long customerId) {
		return orders.findByCustomerIdOrderByIdDesc(customerId).stream().map(OrderResponse::from).toList();
	}

	public OrderResponse get(CurrentUser user, Long orderId) {
		return OrderResponse.from(requireVisible(user, orderId));
	}

	/** Someone else's order gives "not found", so nobody can tell which order ids exist. */
	private Order requireVisible(CurrentUser user, Long orderId) {
		return orders.findWithItemsById(orderId)
				.filter(order -> canSee(user, order))
				.orElseThrow(() -> ApiException.notFound("Order not found"));
	}

	private boolean canSee(CurrentUser user, Order order) {
		return switch (user.role()) {
			case CUSTOMER -> user.id().equals(order.getCustomerId());
			case STORE_STAFF -> user.storeId().equals(order.getStoreId());
			case RIDER -> user.id().equals(order.getRiderId());
			case ADMIN -> true;
		};
	}
}
