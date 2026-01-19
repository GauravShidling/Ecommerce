package com.example.Ecommerce.dto;

import com.example.Ecommerce.model.PaymentStatus;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PaymentResponse {
	String paymentId;
	String orderId;
	Double amount;
	PaymentStatus status;
}


