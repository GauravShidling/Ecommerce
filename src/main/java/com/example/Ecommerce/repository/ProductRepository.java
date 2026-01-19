package com.example.Ecommerce.repository;

import com.example.Ecommerce.model.Product;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProductRepository extends MongoRepository<Product, String> {

	List<Product> findByIdIn(List<String> ids);
}
