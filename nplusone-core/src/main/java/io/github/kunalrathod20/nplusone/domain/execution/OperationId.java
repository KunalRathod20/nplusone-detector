package io.github.kunalrathod20.nplusone.domain.execution;

import java.util.Objects;
import java.util.UUID;

/**
 * Unique identifier for a logical operation during which one or more queries may execute.
 */
public record OperationId(UUID value) {

    public OperationId {
        Objects.requireNonNull(value, "value");
    }

    public static OperationId generate() {
        return new OperationId(UUID.randomUUID());
    }

    public static OperationId of(UUID value) {
        return new OperationId(value);
    }

    public static OperationId of(String value) {
        return new OperationId(UUID.fromString(value));
    }
}
