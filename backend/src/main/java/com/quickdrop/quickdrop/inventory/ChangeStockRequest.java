package com.quickdrop.quickdrop.inventory;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** A change (+5, -2) rather than a new total, so it stays correct if an order comes in meanwhile. */
public record ChangeStockRequest(@NotNull @Min(-10_000) @Max(10_000) Integer change) {
}
