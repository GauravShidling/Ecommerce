package com.example.Ecommerce.repository;

import com.example.Ecommerce.model.Order;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface OrderRepository extends MongoRepository<Order, String> {

	List<Order> findByUserId(String userId);
}
