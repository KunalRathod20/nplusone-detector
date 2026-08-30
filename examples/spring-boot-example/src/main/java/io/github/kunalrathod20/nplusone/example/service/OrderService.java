package io.github.kunalrathod20.nplusone.example.service;

import io.github.kunalrathod20.nplusone.domain.execution.ContextKind;
import io.github.kunalrathod20.nplusone.example.domain.Order;
import io.github.kunalrathod20.nplusone.example.repository.OrderRepository;
import io.github.kunalrathod20.nplusone.hibernate.observation.ObservedOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Contains an intentionally inefficient operation that triggers lazy-loading N+1 queries.
 * <p>
 * This service exists to exercise query observation. N+1 detection is not implemented.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ObservedOperations observedOperations;

    public OrderService(OrderRepository orderRepository, ObservedOperations observedOperations) {
        this.orderRepository = orderRepository;
        this.observedOperations = observedOperations;
    }

    @Transactional(readOnly = true)
    public List<String> loadOrderProductNames() {
        return observedOperations.run(
                ContextKind.TEST,
                "loadOrderProductNames",
                this::loadOrderProductNamesWithinScope
        );
    }

    private List<String> loadOrderProductNamesWithinScope() {
        List<Order> orders = orderRepository.findAll();
        List<String> names = new ArrayList<>(orders.size());
        for (Order order : orders) {
            names.add(order.getProduct().getName());
        }
        return names;
    }
}
