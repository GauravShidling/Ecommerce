package com.example.Ecommerce.controller;

import com.example.Ecommerce.dto.CreateOrderRequest;
import com.example.Ecommerce.dto.OrderDetailsResponse;
import com.example.Ecommerce.dto.OrderResponse;
import com.example.Ecommerce.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService orderService;

	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public OrderResponse createOrder(@Valid @RequestBody CreateOrderRequest request) {
		return orderService.createOrderFromCart(request);
	}

	@GetMapping("/{orderId}")
	public OrderDetailsResponse getOrder(@PathVariable String orderId) {
		return orderService.getOrderDetails(orderId);
	}
}

