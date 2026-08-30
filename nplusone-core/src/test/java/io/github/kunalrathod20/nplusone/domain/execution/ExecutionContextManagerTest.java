package io.github.kunalrathod20.nplusone.domain.execution;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExecutionContextManagerTest {

    private final ExecutionContextManager manager = new ExecutionContextManager();

    @AfterEach
    void tearDown() {
        manager.clear();
    }

    @Test
    void opensAndClosesScope() {
        ExecutionContext context = ExecutionContext.begin(ContextKind.TEST, "loadOrders");

        try (ExecutionScope scope = manager.open(context)) {
            assertThat(manager.isActive()).isTrue();
            assertThat(manager.current()).contains(context);
            assertThat(scope.operationId()).isEqualTo(context.operationId());
        }

        assertThat(manager.isActive()).isFalse();
        assertThat(manager.current()).isEmpty();
    }

    @Test
    void rejectsNestedScopes() {
        ExecutionContext outer = ExecutionContext.begin(ContextKind.TEST, "outer");
        manager.open(outer);

        assertThatThrownBy(() -> manager.open(ExecutionContext.begin(ContextKind.TEST, "inner")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("nested");
    }

    @Test
    void scopeCloseIsIdempotent() {
        ExecutionScope scope = manager.open(ExecutionContext.begin(ContextKind.TEST, "op"));
        scope.close();
        scope.close();

        assertThat(manager.isActive()).isFalse();
    }

    @Test
    void clearRemovesActiveContext() {
        manager.open(ExecutionContext.begin(ContextKind.TEST));
        manager.clear();
        assertThat(manager.isActive()).isFalse();
    }

    @Test
    void nextOperationDoesNotReusePreviousContext() {
        OperationId firstId;
        try (ExecutionScope scope = manager.open(ExecutionContext.begin(ContextKind.TEST, "first"))) {
            firstId = scope.operationId();
        }

        OperationId secondId;
        try (ExecutionScope scope = manager.open(ExecutionContext.begin(ContextKind.TEST, "second"))) {
            secondId = scope.operationId();
        }

        assertThat(secondId).isNotEqualTo(firstId);
    }
}
