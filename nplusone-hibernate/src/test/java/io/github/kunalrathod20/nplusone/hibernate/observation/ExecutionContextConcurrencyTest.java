package io.github.kunalrathod20.nplusone.hibernate.observation;

import io.github.kunalrathod20.nplusone.domain.execution.ContextKind;
import io.github.kunalrathod20.nplusone.domain.execution.ExecutionContext;
import io.github.kunalrathod20.nplusone.domain.execution.ExecutionContextManager;
import io.github.kunalrathod20.nplusone.domain.execution.OperationId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class ExecutionContextConcurrencyTest {

    private final ExecutionContextManager manager = new ExecutionContextManager();
    private final ThreadLocalQueryObservationCollector collector = new ThreadLocalQueryObservationCollector();
    private final ObservedQueryFactory factory = new ObservedQueryFactory(manager);

    @AfterEach
    void tearDown() {
        manager.clear();
        collector.remove();
    }

    @Test
    void isolatesConcurrentOperations() throws InterruptedException {
        int threadCount = 4;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        Map<OperationId, Integer> observationsPerOperation = new ConcurrentHashMap<>();

        for (int index = 0; index < threadCount; index++) {
            executor.submit(() -> {
                try {
                    startLatch.await();
                    ExecutionContext context = ExecutionContext.begin(ContextKind.TEST, "concurrent-op");
                    try (var scope = manager.open(context)) {
                        collector.record(factory.create("select 1", Instant.now()));
                        collector.record(factory.create("select 2", Instant.now()));
                    }
                    observationsPerOperation.put(context.operationId(), collector.observationsFor(context.operationId()).size());
                    collector.clear();
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        assertThat(doneLatch.await(5, TimeUnit.SECONDS)).isTrue();
        executor.shutdown();

        assertThat(observationsPerOperation).hasSize(threadCount);
        assertThat(Set.copyOf(observationsPerOperation.values())).containsExactly(2);
    }
}
