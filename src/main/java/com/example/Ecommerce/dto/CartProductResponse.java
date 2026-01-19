package com.example.Ecommerce.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CartProductResponse {
	String id;
	String name;
	Double price;
}
