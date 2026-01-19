package com.example.Ecommerce.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PaymentWebhookRequest {

	@NotBlank
	private String orderId;

	@NotBlank
	private String paymentId;

	@NotBlank
	private String status; // SUCCESS / FAILED
}


