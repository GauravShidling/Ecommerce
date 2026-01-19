package com.example.Ecommerce.dto;

import com.example.Ecommerce.model.OrderStatus;
import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class OrderResponse {
	String id;
	String userId;
	Double totalAmount;
	OrderStatus status;
	List<OrderItemResponse> items;
}


