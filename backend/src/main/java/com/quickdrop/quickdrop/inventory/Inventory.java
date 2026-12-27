package com.quickdrop.quickdrop.inventory;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * How many units of one product one store has.
 * There is no setter for quantity on purpose: stock only changes through the
 * atomic UPDATE queries in InventoryRepository.
 */
@Entity
public class Inventory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private Long storeId;
	private Long productId;
	private int quantity;

	protected Inventory() {
	} // for JPA

	public Inventory(Long storeId, Long productId, int quantity) {
		this.storeId = storeId;
		this.productId = productId;
		this.quantity = quantity;
	}

	public Long getId() {
		return id;
	}

	public Long getStoreId() {
		return storeId;
	}

	public Long getProductId() {
		return productId;
	}

	public int getQuantity() {
		return quantity;
	}
}
