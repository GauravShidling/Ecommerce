package com.example.Ecommerce.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CartItemResponse {
	String id;
	String userId;
	String productId;
	Integer quantity;
	CartProductResponse product;
}
