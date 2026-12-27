package com.quickdrop.quickdrop.order;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class OrderItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "order_id")
	private Order order;
	private Long productId;
	private String productName;
	private long unitPricePaise;
	private int quantity;

	protected OrderItem() {
	} // for JPA

	OrderItem(Order order, Long productId, String productName, long unitPricePaise, int quantity) {
		this.order = order;
		this.productId = productId;
		this.productName = productName;
		this.unitPricePaise = unitPricePaise;
		this.quantity = quantity;
	}

	public Long getId() {
		return id;
	}

	public Long getProductId() {
		return productId;
	}

	public String getProductName() {
		return productName;
	}

	public long getUnitPricePaise() {
		return unitPricePaise;
	}

	public int getQuantity() {
		return quantity;
	}
}
