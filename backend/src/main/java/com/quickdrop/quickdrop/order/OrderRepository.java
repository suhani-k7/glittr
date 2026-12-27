package com.quickdrop.quickdrop.order;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/** @EntityGraph loads an order's items in the same query instead of one extra query per order. */
public interface OrderRepository extends JpaRepository<Order, Long> {

	@EntityGraph(attributePaths = "items")
	Optional<Order> findByCustomerIdAndIdempotencyKey(Long customerId, String idempotencyKey);

	@EntityGraph(attributePaths = "items")
	Optional<Order> findWithItemsById(Long id);

	@EntityGraph(attributePaths = "items")
	List<Order> findByCustomerIdOrderByIdDesc(Long customerId);
}
