package com.quickdrop.quickdrop.order;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

/**
 * Users, stores and products belong to other modules, so an order keeps only their ids.
 * Status and rider have no setters: they only change through the conditional UPDATE
 * queries in OrderRepository.
 */
@Entity
@Table(name = "orders") // ORDER is a reserved word in SQL
public class Order {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private Long customerId;
	private Long storeId;
	private Long riderId;
	@Enumerated(EnumType.STRING)
	private OrderStatus status;
	private long totalPaise;
	private String pincode;
	private String deliveryAddress;
	private String idempotencyKey;
	private Instant createdAt;
	private Instant updatedAt;

	@OneToMany(mappedBy = "order", cascade = CascadeType.PERSIST)
	@OrderBy("id")
	private List<OrderItem> items = new ArrayList<>();

	protected Order() {
	} // for JPA

	public Order(Long customerId, Long storeId, String pincode, String deliveryAddress, String idempotencyKey) {
		this.customerId = customerId;
		this.storeId = storeId;
		this.pincode = pincode;
		this.deliveryAddress = deliveryAddress;
		this.idempotencyKey = idempotencyKey;
		this.status = OrderStatus.PLACED;
		this.createdAt = Instant.now();
		this.updatedAt = createdAt;
	}

	public void addItem(Long productId, String productName, long unitPricePaise, int quantity) {
		items.add(new OrderItem(this, productId, productName, unitPricePaise, quantity));
		totalPaise += unitPricePaise * quantity;
	}

	public Long getId() {
		return id;
	}

	public Long getCustomerId() {
		return customerId;
	}

	public Long getStoreId() {
		return storeId;
	}

	public Long getRiderId() {
		return riderId;
	}

	public OrderStatus getStatus() {
		return status;
	}

	public long getTotalPaise() {
		return totalPaise;
	}

	public String getPincode() {
		return pincode;
	}

	public String getDeliveryAddress() {
		return deliveryAddress;
	}

	public String getIdempotencyKey() {
		return idempotencyKey;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public List<OrderItem> getItems() {
		return items;
	}
}
