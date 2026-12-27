package com.quickdrop.quickdrop.order;

import java.util.List;

import com.quickdrop.quickdrop.common.CurrentUser;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final CheckoutService checkoutService;
	private final OrderService orderService;

	public OrderController(CheckoutService checkoutService, OrderService orderService) {
		this.checkoutService = checkoutService;
		this.orderService = orderService;
	}

	/** 201 for a new order, 200 when the key was already used and the earlier order is returned. */
	@PostMapping
	ResponseEntity<OrderResponse> place(@AuthenticationPrincipal Jwt jwt,
			@RequestHeader("Idempotency-Key") @NotBlank @Size(max = 100) String idempotencyKey,
			@Valid @RequestBody PlaceOrderRequest request) {
		CheckoutService.Result result = checkoutService.placeOrder(CurrentUser.from(jwt).id(), idempotencyKey, request);
		return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK).body(result.order());
	}

	@GetMapping
	List<OrderResponse> listMine(@AuthenticationPrincipal Jwt jwt) {
		return orderService.listForCustomer(CurrentUser.from(jwt).id());
	}

	@GetMapping("/{id}")
	OrderResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
		return orderService.get(CurrentUser.from(jwt), id);
	}

	/** Riders are blocked in SecurityConfig. */
	@PostMapping("/{id}/cancel")
	OrderResponse cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
		return orderService.cancel(CurrentUser.from(jwt), id);
	}
}
