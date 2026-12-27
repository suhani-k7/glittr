package com.quickdrop.quickdrop.catalog;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Used to add and to update a product. Inactive products are hidden from customers. */
public record ProductRequest(
		@NotBlank @Size(max = 100) String name,
		@NotBlank @Size(max = 500) String description,
		@NotBlank @Size(max = 50) String category,
		@NotNull @Positive @Max(10_000_000) Long pricePaise,
		Boolean active) {

	boolean isActive() {
		return active == null || active;
	}
}
