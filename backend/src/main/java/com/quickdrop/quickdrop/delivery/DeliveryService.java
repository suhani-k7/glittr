package com.quickdrop.quickdrop.delivery;

import java.util.List;

import com.quickdrop.quickdrop.common.CurrentUser;
import com.quickdrop.quickdrop.order.OrderResponse;
import com.quickdrop.quickdrop.order.OrderService;
import com.quickdrop.quickdrop.order.OrderStatus;

import org.springframework.stereotype.Service;

/**
 * The rider's side of an order. The rider is stored on the order itself, so this module has no
 * tables of its own and goes through OrderService.
 */
@Service
public class DeliveryService {

	private final OrderService orders;

	public DeliveryService(OrderService orders) {
		this.orders = orders;
	}

	public List<OrderResponse> listAvailable() {
		return orders.listClaimable();
	}

	public List<OrderResponse> listMine(CurrentUser rider) {
		return orders.listForRider(rider.id());
	}

	public OrderResponse claim(CurrentUser rider, Long orderId) {
		return orders.claim(rider, orderId);
	}

	public OrderResponse pickUp(CurrentUser rider, Long orderId) {
		return orders.advance(rider, orderId, OrderStatus.OUT_FOR_DELIVERY);
	}

	public OrderResponse deliver(CurrentUser rider, Long orderId) {
		return orders.advance(rider, orderId, OrderStatus.DELIVERED);
	}
}
