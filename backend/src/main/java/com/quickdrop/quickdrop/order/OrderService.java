package com.quickdrop.quickdrop.order;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import com.quickdrop.quickdrop.common.ApiException;
import com.quickdrop.quickdrop.common.CurrentUser;
import com.quickdrop.quickdrop.common.Role;
import com.quickdrop.quickdrop.inventory.InventoryService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

	private final OrderRepository orders;
	private final InventoryService inventory;

	public OrderService(OrderRepository orders, InventoryService inventory) {
		this.orders = orders;
		this.inventory = inventory;
	}

	public List<OrderResponse> listForCustomer(Long customerId) {
		return toResponses(orders.findByCustomerIdOrderByIdDesc(customerId));
	}

	public List<OrderResponse> listForStore(Long storeId) {
		return toResponses(orders.findByStoreIdOrderByIdDesc(storeId));
	}

	public List<OrderResponse> listForRider(Long riderId) {
		return toResponses(orders.findByRiderIdOrderByIdDesc(riderId));
	}

	public List<OrderResponse> listClaimable() {
		return toResponses(orders.findByStatusAndRiderIdIsNullOrderById(OrderStatus.PACKED));
	}

	public OrderResponse get(CurrentUser user, Long orderId) {
		return OrderResponse.from(requireVisible(user, orderId));
	}

	/** Used for PACKED, OUT_FOR_DELIVERY and DELIVERED. Cancelling has extra rules, see below. */
	@Transactional
	public OrderResponse advance(CurrentUser user, Long orderId, OrderStatus target) {
		requireVisible(user, orderId);
		changeStatus(user, orderId, OrderStatus.allowedBefore(target), target);
		return get(user, orderId);
	}

	/** Customers can cancel until the order is packed; staff and admins until it leaves the store. */
	@Transactional
	public OrderResponse cancel(CurrentUser user, Long orderId) {
		Order order = requireVisible(user, orderId);
		Set<OrderStatus> from = user.role() == Role.CUSTOMER
				? Set.of(OrderStatus.PLACED)
				: OrderStatus.allowedBefore(OrderStatus.CANCELLED);
		// Only one of several simultaneous cancels gets past this line, so stock is restored once.
		changeStatus(user, orderId, from, OrderStatus.CANCELLED);
		// Same product order as checkout, to avoid deadlocks.
		order.getItems().stream()
				.sorted(Comparator.comparing(OrderItem::getProductId))
				.forEach(item -> inventory.restore(order.getStoreId(), item.getProductId(), item.getQuantity()));
		return get(user, orderId);
	}

	/** Gives a packed order to the first rider who asks. */
	@Transactional
	public OrderResponse claim(CurrentUser rider, Long orderId) {
		if (orders.claim(orderId, rider.id(), OrderStatus.PACKED, Instant.now()) == 0) {
			if (!orders.existsById(orderId)) {
				throw ApiException.notFound("Order not found");
			}
			throw ApiException.conflict("This order is no longer available");
		}
		return get(rider, orderId);
	}

	private void changeStatus(CurrentUser user, Long orderId, Set<OrderStatus> from, OrderStatus target) {
		if (orders.changeStatus(orderId, from, target, Instant.now()) == 0) {
			OrderStatus current = requireVisible(user, orderId).getStatus();
			throw ApiException.conflict("Can't change this order from " + current + " to " + target);
		}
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

	private List<OrderResponse> toResponses(List<Order> found) {
		return found.stream().map(OrderResponse::from).toList();
	}
}
