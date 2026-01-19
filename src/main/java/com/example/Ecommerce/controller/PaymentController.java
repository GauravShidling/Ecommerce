package com.example.Ecommerce.controller;

import com.example.Ecommerce.dto.PaymentRequest;
import com.example.Ecommerce.dto.PaymentResponse;
import com.example.Ecommerce.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

	private final PaymentService paymentService;

	public PaymentController(PaymentService paymentService) {
		this.paymentService = paymentService;
	}

	@PostMapping("/create")
	@ResponseStatus(HttpStatus.CREATED)
	public PaymentResponse createPayment(@Valid @RequestBody PaymentRequest request) {
		return paymentService.createPayment(request);
	}
}

