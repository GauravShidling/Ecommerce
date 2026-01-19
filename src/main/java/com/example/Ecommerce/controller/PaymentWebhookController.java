package com.example.Ecommerce.controller;

import com.example.Ecommerce.dto.PaymentSummaryResponse;
import com.example.Ecommerce.dto.PaymentWebhookRequest;
import com.example.Ecommerce.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhooks")
public class PaymentWebhookController {

	private final PaymentService paymentService;

	public PaymentWebhookController(PaymentService paymentService) {
		this.paymentService = paymentService;
	}

	@PostMapping("/payment")
	@ResponseStatus(HttpStatus.OK)
	public PaymentSummaryResponse handlePaymentWebhook(@Valid @RequestBody PaymentWebhookRequest request) {
		return paymentService.handleWebhook(request);
	}
}

