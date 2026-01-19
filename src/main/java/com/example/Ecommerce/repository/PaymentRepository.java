package com.example.Ecommerce.repository;

import com.example.Ecommerce.model.Payment;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PaymentRepository extends MongoRepository<Payment, String> {

	Optional<Payment> findByOrderId(String orderId);

	Optional<Payment> findByPaymentId(String paymentId);
}
