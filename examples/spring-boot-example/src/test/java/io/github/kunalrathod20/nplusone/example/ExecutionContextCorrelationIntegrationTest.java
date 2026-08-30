package io.github.kunalrathod20.nplusone.example;

import io.github.kunalrathod20.nplusone.domain.execution.ExecutionContextManager;
import io.github.kunalrathod20.nplusone.domain.execution.OperationId;
import io.github.kunalrathod20.nplusone.domain.query.QueryExecution;
import io.github.kunalrathod20.nplusone.example.domain.Order;
import io.github.kunalrathod20.nplusone.example.domain.Product;
import io.github.kunalrathod20.nplusone.example.repository.OrderRepository;
import io.github.kunalrathod20.nplusone.example.repository.ProductRepository;
import io.github.kunalrathod20.nplusone.example.service.OrderService;
import io.github.kunalrathod20.nplusone.hibernate.observation.HibernateStatementInspector;
import io.github.kunalrathod20.nplusone.hibernate.observation.ObservedQueryFactory;
import io.github.kunalrathod20.nplusone.hibernate.observation.QueryObservationCollector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ExecutionContextCorrelationIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private QueryObservationCollector queryObservationCollector;

    @Autowired
    private ExecutionContextManager executionContextManager;

    @Autowired
    private HibernateStatementInspector hibernateStatementInspector;

    @Autowired
    private ObservedQueryFactory observedQueryFactory;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        productRepository.deleteAll();

        Product keyboard = productRepository.save(new Product("Keyboard"));
        Product mouse = productRepository.save(new Product("Mouse"));
        Product monitor = productRepository.save(new Product("Monitor"));

        orderRepository.save(new Order(keyboard));
        orderRepository.save(new Order(mouse));
        orderRepository.save(new Order(monitor));

        queryObservationCollector.clear();
        executionContextManager.clear();
    }

    @Test
    void correlatesAllQueriesWithinOneOperation() {
        orderService.loadOrderProductNames();

        List<QueryExecution> observations = queryObservationCollector.observations();

        assertThat(observations).isNotEmpty();
        assertThat(observations).allMatch(QueryExecution::isScoped);

        Set<OperationId> operationIds = observations.stream()
                .map(QueryExecution::operationId)
                .collect(Collectors.toSet());

        assertThat(operationIds).hasSize(1);
        assertThat(queryObservationCollector.unscopedObservations()).isEmpty();
    }

    @Test
    void isolatesQueriesAcrossSeparateOperations() {
        orderService.loadOrderProductNames();
        List<OperationId> firstOperationIds = operationIdsFromCollector();
        queryObservationCollector.clear();

        orderService.loadOrderProductNames();
        List<OperationId> secondOperationIds = operationIdsFromCollector();

        assertThat(firstOperationIds).hasSize(1);
        assertThat(secondOperationIds).hasSize(1);
        assertThat(firstOperationIds.getFirst()).isNotEqualTo(secondOperationIds.getFirst());
    }

    @Test
    void clearsContextAfterOperationEnds() {
        orderService.loadOrderProductNames();

        assertThat(executionContextManager.isActive()).isFalse();
        assertThat(executionContextManager.current()).isEmpty();
    }

    @Test
    void recordsUnscopedQueriesExplicitly() {
        hibernateStatementInspector.inspect("select 1");

        List<QueryExecution> unscoped = queryObservationCollector.unscopedObservations();

        assertThat(unscoped).hasSize(1);
        assertThat(unscoped.getFirst().isScoped()).isFalse();
        assertThat(unscoped.getFirst().executionContext()).isNull();
    }

    private List<OperationId> operationIdsFromCollector() {
        return queryObservationCollector.observations().stream()
                .map(QueryExecution::operationId)
                .distinct()
                .toList();
    }
}
