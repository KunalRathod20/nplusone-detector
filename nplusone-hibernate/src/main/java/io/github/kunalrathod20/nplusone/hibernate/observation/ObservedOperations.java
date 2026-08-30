package io.github.kunalrathod20.nplusone.hibernate.observation;

import io.github.kunalrathod20.nplusone.domain.execution.ContextKind;
import io.github.kunalrathod20.nplusone.domain.execution.ExecutionContext;
import io.github.kunalrathod20.nplusone.domain.execution.ExecutionContextManager;
import io.github.kunalrathod20.nplusone.domain.execution.ExecutionScope;
import io.github.kunalrathod20.nplusone.domain.execution.OperationId;
import io.github.kunalrathod20.nplusone.domain.query.QueryExecution;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Runs application work inside an explicit logical operation boundary.
 */
public final class ObservedOperations {

    private final ExecutionContextManager executionContextManager;

    public ObservedOperations(ExecutionContextManager executionContextManager) {
        this.executionContextManager = Objects.requireNonNull(executionContextManager, "executionContextManager");
    }

    public <T> T run(ContextKind kind, String operationLabel, Supplier<T> operation) {
        Objects.requireNonNull(operation, "operation");
        ExecutionContext context = ExecutionContext.begin(kind, operationLabel);
        try (ExecutionScope scope = executionContextManager.open(context)) {
            return operation.get();
        }
    }

    public void run(ContextKind kind, String operationLabel, Runnable operation) {
        run(kind, operationLabel, () -> {
            operation.run();
            return null;
        });
    }

    public OperationId currentOperationId() {
        return executionContextManager.current()
                .map(ExecutionContext::operationId)
                .orElse(null);
    }

    public List<QueryExecution> observationsFor(
            QueryObservationCollector collector,
            OperationId operationId
    ) {
        return collector.observationsFor(operationId);
    }
}
