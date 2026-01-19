package com.example.Ecommerce.dto;

import com.example.Ecommerce.model.OrderStatus;
import java.time.Instant;
import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class OrderDetailsResponse {
	String id;
	String userId;
	Double totalAmount;
	OrderStatus status;
	Instant createdAt;
	PaymentSummaryResponse payment;
	List<OrderItemResponse> items;
}
