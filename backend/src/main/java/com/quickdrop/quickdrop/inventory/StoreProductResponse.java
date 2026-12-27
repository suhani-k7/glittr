package com.quickdrop.quickdrop.inventory;

/** A product together with how many units one store has. */
public record StoreProductResponse(Long id, String name, String description, String category, long pricePaise,
		boolean active, int stock) {
}
