package com.example.Ecommerce.service;

import com.example.Ecommerce.dto.ProductCreateRequest;
import com.example.Ecommerce.dto.ProductResponse;
import com.example.Ecommerce.model.Product;
import com.example.Ecommerce.repository.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

	private final ProductRepository productRepository;

	public ProductService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	public ProductResponse createProduct(ProductCreateRequest request) {
		Product product = Product.builder()
			.name(request.getName())
			.description(request.getDescription())
			.price(request.getPrice())
			.stock(request.getStock())
			.build();

		Product saved = productRepository.save(product);
		return toResponse(saved);
	}

	public List<ProductResponse> getAllProducts() {
		return productRepository.findAll()
			.stream()
			.map(this::toResponse)
			.toList();
	}

	private ProductResponse toResponse(Product product) {
		return ProductResponse.builder()
			.id(product.getId())
			.name(product.getName())
			.description(product.getDescription())
			.price(product.getPrice())
			.stock(product.getStock())
			.build();
	}
}
