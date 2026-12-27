package com.quickdrop.quickdrop.catalog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateStoreRequest(
		@NotBlank @Size(max = 100) String name,
		@NotBlank @Size(max = 255) String address) {
}
