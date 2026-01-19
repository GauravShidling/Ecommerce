package com.example.Ecommerce.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class OrderItemResponse {
	String productId;
	Integer quantity;
	Double price;
}


