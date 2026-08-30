package io.github.kunalrathod20.nplusone.example.repository;

import io.github.kunalrathod20.nplusone.example.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
