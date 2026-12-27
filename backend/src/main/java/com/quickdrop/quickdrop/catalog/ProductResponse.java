package com.quickdrop.quickdrop.catalog;

public record ProductResponse(Long id, String name, String description, String category, long pricePaise,
		boolean active) {

	static ProductResponse from(Product product) {
		return new ProductResponse(product.getId(), product.getName(), product.getDescription(),
				product.getCategory(), product.getPricePaise(), product.isActive());
	}
}
