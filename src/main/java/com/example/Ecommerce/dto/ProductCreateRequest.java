package com.example.Ecommerce.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class ProductCreateRequest {

	@NotBlank
	private String name;

	private String description;

	@NotNull
	@Positive
	private Double price;

	@NotNull
	@Min(0)
	private Integer stock;
}


