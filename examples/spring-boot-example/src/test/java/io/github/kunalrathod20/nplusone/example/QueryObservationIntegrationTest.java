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
class QueryObservationIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private QueryObservationCollector queryObservationCollector;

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
    }

    @Test
    void observesParentAndRepeatedChildQueries() {
        List<String> names = orderService.loadOrderProductNames();

        assertThat(names).containsExactly("Keyboard", "Mouse", "Monitor");

        List<QueryExecution> observations = queryObservationCollector.observations();

        assertThat(observations).isNotEmpty();

        long orderQueries = countQueriesReferencing(observations, "orders");
        long productQueries = countQueriesReferencing(observations, "product");

        assertThat(orderQueries).isGreaterThanOrEqualTo(1);
        assertThat(productQueries).isGreaterThanOrEqualTo(3);
        assertThat(observations.size()).isGreaterThanOrEqualTo(4);
    }

    @Test
    void preservesRawSqlWithoutNormalization() {
        orderService.loadOrderProductNames();

        List<QueryExecution> observations = queryObservationCollector.observations();

        assertThat(observations)
                .allSatisfy(execution -> assertThat(execution.sql()).isNotBlank())
                .anySatisfy(execution -> assertThat(normalize(execution.sql())).contains("product"));
    }

    @Test
    void capturesApplicationSourceLocationWhenAvailable() {
        orderService.loadOrderProductNames();

        boolean hasExampleSource = queryObservationCollector.observations().stream()
                .map(QueryExecution::sourceLocation)
                .anyMatch(location -> location.className() != null
                        && location.className().startsWith("io.github.kunalrathod20.nplusone.example."));

        assertThat(hasExampleSource).isTrue();
    }

    private static long countQueriesReferencing(List<QueryExecution> observations, String tableName) {
        return observations.stream()
                .map(QueryExecution::sql)
                .map(QueryObservationIntegrationTest::normalize)
                .filter(sql -> sql.contains(tableName))
                .count();
    }

    private static String normalize(String sql) {
        return sql.toLowerCase().replace("\"", "");
    }
}
