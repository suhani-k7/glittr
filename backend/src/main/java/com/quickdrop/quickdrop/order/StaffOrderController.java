package com.quickdrop.quickdrop.order;

import java.util.List;

import com.quickdrop.quickdrop.common.CurrentUser;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/staff/orders")
public class StaffOrderController {

	private final OrderService orderService;

	public StaffOrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@GetMapping
	List<OrderResponse> list(@AuthenticationPrincipal Jwt jwt) {
		return orderService.listForStore(CurrentUser.from(jwt).storeId());
	}

	@PostMapping("/{id}/pack")
	OrderResponse pack(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
		return orderService.advance(CurrentUser.from(jwt), id, OrderStatus.PACKED);
	}
}
