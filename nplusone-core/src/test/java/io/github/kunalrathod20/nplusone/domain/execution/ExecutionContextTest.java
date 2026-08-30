package io.github.kunalrathod20.nplusone.domain.execution;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExecutionContextTest {

    @Test
    void createsContextWithLabel() {
        OperationId operationId = OperationId.generate();
        Instant startedAt = Instant.parse("2026-01-01T00:00:00Z");
        ExecutionContext context = new ExecutionContext(
                operationId,
                startedAt,
                ContextKind.HTTP_REQUEST,
                "GET /orders"
        );

        assertThat(context.operationId()).isEqualTo(operationId);
        assertThat(context.startedAt()).isEqualTo(startedAt);
        assertThat(context.kind()).isEqualTo(ContextKind.HTTP_REQUEST);
        assertThat(context.operationLabel()).isEqualTo("GET /orders");
    }

    @Test
    void beginCreatesContextWithGeneratedId() {
        ExecutionContext context = ExecutionContext.begin(ContextKind.BACKGROUND_JOB, "nightly-sync");

        assertThat(context.operationId()).isNotNull();
        assertThat(context.startedAt()).isNotNull();
        assertThat(context.kind()).isEqualTo(ContextKind.BACKGROUND_JOB);
        assertThat(context.operationLabel()).isEqualTo("nightly-sync");
    }

    @Test
    void rejectsNullOperationId() {
        assertThatThrownBy(() -> new ExecutionContext(null, Instant.now(), ContextKind.TEST, null))
                .isInstanceOf(NullPointerException.class);
    }
}
