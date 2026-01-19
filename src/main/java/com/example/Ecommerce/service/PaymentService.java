package com.example.Ecommerce.service;

import com.example.Ecommerce.dto.PaymentRequest;
import com.example.Ecommerce.dto.PaymentResponse;
import com.example.Ecommerce.dto.PaymentSummaryResponse;
import com.example.Ecommerce.dto.PaymentWebhookRequest;
import com.example.Ecommerce.model.Order;
import com.example.Ecommerce.model.OrderStatus;
import com.example.Ecommerce.model.Payment;
import com.example.Ecommerce.model.PaymentStatus;
import com.example.Ecommerce.repository.OrderRepository;
import com.example.Ecommerce.repository.PaymentRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

@Service
public class PaymentService {

	private final OrderRepository orderRepository;
	private final PaymentRepository paymentRepository;
	private final RestTemplate restTemplate;

	@Value("${mock.payment.webhookUrl}")
	private String webhookUrl;

	@Value("${mock.payment.callbackDelayMs:3000}")
	private long callbackDelayMs;

	public PaymentService(OrderRepository orderRepository, PaymentRepository paymentRepository, RestTemplate restTemplate) {
		this.orderRepository = orderRepository;
		this.paymentRepository = paymentRepository;
		this.restTemplate = restTemplate;
	}

	public PaymentResponse createPayment(PaymentRequest request) {
		Order order = orderRepository.findById(request.getOrderId())
			.orElseThrow(() -> new IllegalArgumentException("Order not found"));

		if (order.getStatus() != OrderStatus.CREATED) {
			throw new IllegalStateException("Order is not in CREATED state");
		}

		if (!order.getTotalAmount().equals(request.getAmount())) {
			throw new IllegalArgumentException("Amount does not match order total");
		}

		paymentRepository.findByOrderId(order.getId()).ifPresent(p -> {
			throw new IllegalStateException("Payment already exists for this order");
		});

		String paymentId = "pay_mock_" + UUID.randomUUID();

		Payment payment = Payment.builder()
			.orderId(order.getId())
			.amount(request.getAmount())
			.status(PaymentStatus.PENDING)
			.paymentId(paymentId)
			.createdAt(Instant.now())
			.build();

		Payment saved = paymentRepository.save(payment);

		triggerMockGateway(saved);

		return PaymentResponse.builder()
			.paymentId(saved.getPaymentId())
			.orderId(saved.getOrderId())
			.amount(saved.getAmount())
			.status(saved.getStatus())
			.build();
	}

	@Async
	void triggerMockGateway(Payment payment) {
		try {
			Thread.sleep(callbackDelayMs);
		}
		catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			return;
		}

		PaymentWebhookRequest payload = new PaymentWebhookRequest();
		payload.setOrderId(payment.getOrderId());
		payload.setPaymentId(payment.getPaymentId());
		payload.setStatus("SUCCESS");

		// fire and forget; errors are ignored here
		try {
			restTemplate.postForEntity(webhookUrl, payload, Void.class);
		}
		catch (Exception ignored) {
		}
	}

	@Transactional
	public PaymentSummaryResponse handleWebhook(PaymentWebhookRequest request) {
		Payment payment = paymentRepository.findByPaymentId(request.getPaymentId())
			.orElseThrow(() -> new IllegalArgumentException("Payment not found"));

		Order order = orderRepository.findById(payment.getOrderId())
			.orElseThrow(() -> new IllegalStateException("Order not found for payment"));

		PaymentStatus newStatus = "SUCCESS".equalsIgnoreCase(request.getStatus())
			? PaymentStatus.SUCCESS
			: PaymentStatus.FAILED;

		// idempotent: if already in final state, just return
		if (payment.getStatus() == PaymentStatus.SUCCESS || payment.getStatus() == PaymentStatus.FAILED) {
			return toSummary(payment);
		}

		payment.setStatus(newStatus);
		paymentRepository.save(payment);

		if (newStatus == PaymentStatus.SUCCESS) {
			order.setStatus(OrderStatus.PAID);
		}
		else {
			order.setStatus(OrderStatus.FAILED);
		}
		orderRepository.save(order);

		return toSummary(payment);
	}

	private PaymentSummaryResponse toSummary(Payment payment) {
		return PaymentSummaryResponse.builder()
			.id(payment.getId())
			.paymentId(payment.getPaymentId())
			.status(payment.getStatus())
			.amount(payment.getAmount())
			.build();
	}
}


