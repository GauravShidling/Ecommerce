package com.example.Ecommerce.dto;

import com.example.Ecommerce.model.PaymentStatus;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PaymentSummaryResponse {
	String id;
	String paymentId;
	PaymentStatus status;
	Double amount;
}


