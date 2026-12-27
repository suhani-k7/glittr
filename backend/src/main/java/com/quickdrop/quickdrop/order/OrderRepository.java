package com.quickdrop.quickdrop.order;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

/**
 * @EntityGraph loads an order's items in the same query instead of one extra query per order.
 * The UPDATE queries check and change an order in one step and return 0 if someone else got
 * there first. clearAutomatically makes the next read come from the database, not from memory.
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

	@EntityGraph(attributePaths = "items")
	Optional<Order> findByCustomerIdAndIdempotencyKey(Long customerId, String idempotencyKey);

	@EntityGraph(attributePaths = "items")
	Optional<Order> findWithItemsById(Long id);

	@EntityGraph(attributePaths = "items")
	List<Order> findByCustomerIdOrderByIdDesc(Long customerId);

	@EntityGraph(attributePaths = "items")
	List<Order> findByStoreIdOrderByIdDesc(Long storeId);

	@EntityGraph(attributePaths = "items")
	List<Order> findByRiderIdOrderByIdDesc(Long riderId);

	/** Oldest first, so the order that has waited longest is at the top. */
	@EntityGraph(attributePaths = "items")
	List<Order> findByStatusAndRiderIdIsNullOrderById(OrderStatus status);

	@Modifying(clearAutomatically = true)
	@Query("update Order o set o.status = :to, o.updatedAt = :now where o.id = :id and o.status in :from")
	int changeStatus(Long id, Collection<OrderStatus> from, OrderStatus to, Instant now);

	@Modifying(clearAutomatically = true)
	@Query("""
			update Order o set o.riderId = :riderId, o.updatedAt = :now
			where o.id = :id and o.riderId is null and o.status = :claimable""")
	int claim(Long id, Long riderId, OrderStatus claimable, Instant now);
}
