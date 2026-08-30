package io.github.kunalrathod20.nplusone.example.repository;

import io.github.kunalrathod20.nplusone.example.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
