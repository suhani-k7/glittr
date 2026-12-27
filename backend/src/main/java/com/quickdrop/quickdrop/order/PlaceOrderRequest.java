package com.quickdrop.quickdrop.order;

import java.util.List;

import com.quickdrop.quickdrop.catalog.ValidPincode;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * expectedTotalPaise is the total the customer saw. It is only compared with the real
 * total, never used as the price, so a customer can't choose what to pay.
 */
public record PlaceOrderRequest(
		@NotNull Long storeId,
		@ValidPincode String pincode,
		@NotBlank @Size(max = 255) String deliveryAddress,
		@NotNull Long expectedTotalPaise,
		@NotEmpty @Size(max = 50) List<@NotNull @Valid Item> items) {

	public record Item(@NotNull Long productId, @NotNull @Min(1) @Max(50) Integer quantity) {
	}
}
