package io.github.kunalrathod20.nplusone.example;

import io.github.kunalrathod20.nplusone.domain.query.QueryExecution;
import io.github.kunalrathod20.nplusone.domain.query.QueryFingerprint;
import io.github.kunalrathod20.nplusone.example.domain.Order;
import io.github.kunalrathod20.nplusone.example.domain.Product;
import io.github.kunalrathod20.nplusone.example.repository.OrderRepository;
import io.github.kunalrathod20.nplusone.example.repository.ProductRepository;
import io.github.kunalrathod20.nplusone.example.service.OrderService;
import io.github.kunalrathod20.nplusone.hibernate.observation.QueryObservationCollector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class QueryFingerprintIntegrationTest {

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
    void repeatedProductQueriesShareFingerprintDespiteDifferentRawSql() {
        orderService.loadOrderProductNames();

        List<QueryExecution> productQueries = queryObservationCollector.observations().stream()
                .filter(execution -> tableReference(execution.sql(), "products"))
                .toList();

        assertThat(productQueries).hasSizeGreaterThanOrEqualTo(3);
        assertThat(productQueries).allSatisfy(execution -> assertThat(execution.hasFingerprint()).isTrue());

        QueryFingerprint sharedFingerprint = productQueries.getFirst().fingerprint();
        assertThat(sharedFingerprint.normalizedSql()).contains("from products");
        assertThat(productQueries)
                .extracting(QueryExecution::fingerprint)
                .containsOnly(sharedFingerprint);
    }

    @Test
    void orderAndProductQueriesHaveDifferentFingerprints() {
        orderService.loadOrderProductNames();

        List<QueryExecution> observations = queryObservationCollector.observations();

        List<QueryFingerprint> orderFingerprints = observations.stream()
                .filter(execution -> tableReference(execution.sql(), "orders"))
                .map(QueryExecution::fingerprint)
                .filter(fingerprint -> fingerprint != null)
                .distinct()
                .toList();

        List<QueryFingerprint> productFingerprints = observations.stream()
                .filter(execution -> tableReference(execution.sql(), "products"))
                .map(QueryExecution::fingerprint)
                .filter(fingerprint -> fingerprint != null)
                .distinct()
                .toList();

        assertThat(orderFingerprints).isNotEmpty();
        assertThat(productFingerprints).isNotEmpty();
        assertThat(orderFingerprints).doesNotContainAnyElementsOf(productFingerprints);
    }

    private static boolean tableReference(String sql, String tableName) {
        return normalize(sql).contains("from " + tableName);
    }

    private static String normalize(String sql) {
        return sql.toLowerCase().replace("\"", "");
    }
}
