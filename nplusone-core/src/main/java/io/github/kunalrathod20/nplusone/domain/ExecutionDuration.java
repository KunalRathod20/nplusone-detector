package io.github.kunalrathod20.nplusone.domain;

import java.time.Duration;
import java.util.Objects;

/**
 * Non-negative elapsed time for a single database query execution.
 */
public record ExecutionDuration(Duration value) {

    public ExecutionDuration {
        Objects.requireNonNull(value, "value");
        if (value.isNegative()) {
            throw new IllegalArgumentException("duration cannot be negative: " + value);
        }
    }

    public static ExecutionDuration ofMillis(long millis) {
        return new ExecutionDuration(Duration.ofMillis(millis));
    }

    public long toMillis() {
        return value.toMillis();
    }
}
