package com.example.Ecommerce.service;

import com.example.Ecommerce.dto.CreateOrderRequest;
import com.example.Ecommerce.dto.OrderDetailsResponse;
import com.example.Ecommerce.dto.OrderItemResponse;
import com.example.Ecommerce.dto.OrderResponse;
import com.example.Ecommerce.dto.PaymentSummaryResponse;
import com.example.Ecommerce.model.CartItem;
import com.example.Ecommerce.model.Order;
import com.example.Ecommerce.model.OrderItem;
import com.example.Ecommerce.model.OrderStatus;
import com.example.Ecommerce.model.Payment;
import com.example.Ecommerce.model.Product;
import com.example.Ecommerce.repository.CartItemRepository;
import com.example.Ecommerce.repository.OrderItemRepository;
import com.example.Ecommerce.repository.OrderRepository;
import com.example.Ecommerce.repository.PaymentRepository;
import com.example.Ecommerce.repository.ProductRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

	private final CartItemRepository cartItemRepository;
	private final OrderRepository orderRepository;
	private final OrderItemRepository orderItemRepository;
	private final ProductRepository productRepository;
	private final PaymentRepository paymentRepository;

	public OrderService(
		CartItemRepository cartItemRepository,
		OrderRepository orderRepository,
		OrderItemRepository orderItemRepository,
		ProductRepository productRepository,
		PaymentRepository paymentRepository) {
		this.cartItemRepository = cartItemRepository;
		this.orderRepository = orderRepository;
		this.orderItemRepository = orderItemRepository;
		this.productRepository = productRepository;
		this.paymentRepository = paymentRepository;
	}

	@Transactional
	public OrderResponse createOrderFromCart(CreateOrderRequest request) {
		List<CartItem> cartItems = cartItemRepository.findByUserId(request.getUserId());
		if (cartItems.isEmpty()) {
			throw new IllegalStateException("Cart is empty");
		}

		List<String> productIds = cartItems.stream()
			.map(CartItem::getProductId)
			.distinct()
			.toList();

		Map<String, Product> productMap = productRepository.findByIdIn(productIds)
			.stream()
			.collect(Collectors.toMap(Product::getId, p -> p));

		double total = 0.0;
		for (CartItem item : cartItems) {
			Product product = productMap.get(item.getProductId());
			if (product == null) {
				throw new IllegalStateException("Product not found for id: " + item.getProductId());
			}
			if (product.getStock() == null || product.getStock() < item.getQuantity()) {
				throw new IllegalStateException("Insufficient stock for product: " + product.getName());
			}
			total += product.getPrice() * item.getQuantity();
		}

		// decrement stock
		for (CartItem item : cartItems) {
			Product product = productMap.get(item.getProductId());
			product.setStock(product.getStock() - item.getQuantity());
			productRepository.save(product);
		}

		Order order = Order.builder()
			.userId(request.getUserId())
			.totalAmount(total)
			.status(OrderStatus.CREATED)
			.createdAt(Instant.now())
			.build();
		Order savedOrder = orderRepository.save(order);

		for (CartItem item : cartItems) {
			Product product = productMap.get(item.getProductId());
			OrderItem orderItem = OrderItem.builder()
				.orderId(savedOrder.getId())
				.productId(product.getId())
				.quantity(item.getQuantity())
				.price(product.getPrice())
				.build();
			orderItemRepository.save(orderItem);
		}

		cartItemRepository.deleteByUserId(request.getUserId());

		List<OrderItemResponse> items = orderItemRepository.findByOrderId(savedOrder.getId())
			.stream()
			.map(oi -> OrderItemResponse.builder()
				.productId(oi.getProductId())
				.quantity(oi.getQuantity())
				.price(oi.getPrice())
				.build())
			.toList();

		return OrderResponse.builder()
			.id(savedOrder.getId())
			.userId(savedOrder.getUserId())
			.totalAmount(savedOrder.getTotalAmount())
			.status(savedOrder.getStatus())
			.items(items)
			.build();
	}

	public OrderDetailsResponse getOrderDetails(String orderId) {
		Order order = orderRepository.findById(orderId)
			.orElseThrow(() -> new IllegalArgumentException("Order not found"));

		var orderItems = orderItemRepository.findByOrderId(orderId)
			.stream()
			.map(oi -> OrderItemResponse.builder()
				.productId(oi.getProductId())
				.quantity(oi.getQuantity())
				.price(oi.getPrice())
				.build())
			.toList();

		Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);

		PaymentSummaryResponse paymentSummary = payment == null ? null : PaymentSummaryResponse.builder()
			.id(payment.getId())
			.paymentId(payment.getPaymentId())
			.status(payment.getStatus())
			.amount(payment.getAmount())
			.build();

		return OrderDetailsResponse.builder()
			.id(order.getId())
			.userId(order.getUserId())
			.totalAmount(order.getTotalAmount())
			.status(order.getStatus())
			.createdAt(order.getCreatedAt())
			.payment(paymentSummary)
			.items(orderItems)
			.build();
	}
}


