package com.quickdrop.quickdrop.delivery;

import java.util.List;

import com.quickdrop.quickdrop.common.CurrentUser;
import com.quickdrop.quickdrop.order.OrderResponse;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rider/deliveries")
public class DeliveryController {

	private final DeliveryService deliveryService;

	public DeliveryController(DeliveryService deliveryService) {
		this.deliveryService = deliveryService;
	}

	@GetMapping("/available")
	List<OrderResponse> available() {
		return deliveryService.listAvailable();
	}

	@GetMapping
	List<OrderResponse> mine(@AuthenticationPrincipal Jwt jwt) {
		return deliveryService.listMine(CurrentUser.from(jwt));
	}

	@PostMapping("/{orderId}/claim")
	OrderResponse claim(@AuthenticationPrincipal Jwt jwt, @PathVariable Long orderId) {
		return deliveryService.claim(CurrentUser.from(jwt), orderId);
	}

	@PostMapping("/{orderId}/pickup")
	OrderResponse pickUp(@AuthenticationPrincipal Jwt jwt, @PathVariable Long orderId) {
		return deliveryService.pickUp(CurrentUser.from(jwt), orderId);
	}

	@PostMapping("/{orderId}/deliver")
	OrderResponse deliver(@AuthenticationPrincipal Jwt jwt, @PathVariable Long orderId) {
		return deliveryService.deliver(CurrentUser.from(jwt), orderId);
	}
}
