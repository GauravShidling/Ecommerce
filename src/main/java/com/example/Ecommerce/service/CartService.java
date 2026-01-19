package com.example.Ecommerce.service;

import com.example.Ecommerce.dto.AddToCartRequest;
import com.example.Ecommerce.dto.CartItemResponse;
import com.example.Ecommerce.dto.CartProductResponse;
import com.example.Ecommerce.model.CartItem;
import com.example.Ecommerce.model.Product;
import com.example.Ecommerce.repository.CartItemRepository;
import com.example.Ecommerce.repository.ProductRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

	private final CartItemRepository cartItemRepository;
	private final ProductRepository productRepository;

	public CartService(CartItemRepository cartItemRepository, ProductRepository productRepository) {
		this.cartItemRepository = cartItemRepository;
		this.productRepository = productRepository;
	}

	@Transactional
	public CartItemResponse addToCart(AddToCartRequest request) {
		Product product = productRepository.findById(request.getProductId())
			.orElseThrow(() -> new IllegalArgumentException("Product not found"));

		if (product.getStock() == null || product.getStock() < request.getQuantity()) {
			throw new IllegalStateException("Insufficient stock for product: " + product.getName());
		}

		CartItem cartItem = cartItemRepository.findByUserIdAndProductId(request.getUserId(), request.getProductId())
			.orElseGet(() -> CartItem.builder()
				.userId(request.getUserId())
				.productId(request.getProductId())
				.quantity(0)
				.build());

		int newQuantity = cartItem.getQuantity() == null ? request.getQuantity() : cartItem.getQuantity() + request.getQuantity();
		if (product.getStock() < newQuantity) {
			throw new IllegalStateException("Insufficient stock for product: " + product.getName());
		}

		cartItem.setQuantity(newQuantity);
		CartItem saved = cartItemRepository.save(cartItem);

		return toResponse(saved, product);
	}

	public List<CartItemResponse> getCart(String userId) {
		List<CartItem> items = cartItemRepository.findByUserId(userId);
		if (items.isEmpty()) {
			return List.of();
		}

		List<String> productIds = items.stream()
			.map(CartItem::getProductId)
			.distinct()
			.toList();

		Map<String, Product> productMap = productRepository.findByIdIn(productIds)
			.stream()
			.collect(Collectors.toMap(Product::getId, p -> p));

		return items.stream()
			.map(i -> {
				Product p = productMap.get(i.getProductId());
				return toResponse(i, p);
			})
			.toList();
	}

	public void clearCart(String userId) {
		cartItemRepository.deleteByUserId(userId);
	}

	private CartItemResponse toResponse(CartItem item, Product product) {
		CartProductResponse productInfo = null;
		if (product != null) {
			productInfo = CartProductResponse.builder()
				.id(product.getId())
				.name(product.getName())
				.price(product.getPrice())
				.build();
		}

		return CartItemResponse.builder()
			.id(item.getId())
			.userId(item.getUserId())
			.productId(item.getProductId())
			.quantity(item.getQuantity())
			.product(productInfo)
			.build();
	}
}
