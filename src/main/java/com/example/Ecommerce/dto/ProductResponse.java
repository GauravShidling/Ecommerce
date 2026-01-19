package com.example.Ecommerce.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ProductResponse {
	String id;
	String name;
	String description;
	Double price;
	Integer stock;
}


