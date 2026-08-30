package io.github.kunalrathod20.nplusone.domain;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExecutionDurationTest {

    @Test
    void createsFromDuration() {
        ExecutionDuration duration = new ExecutionDuration(Duration.ofMillis(15));

        assertThat(duration.toMillis()).isEqualTo(15);
    }

    @Test
    void createsFromMillisFactory() {
        assertThat(ExecutionDuration.ofMillis(5).toMillis()).isEqualTo(5);
    }

    @Test
    void rejectsNegativeDuration() {
        assertThatThrownBy(() -> new ExecutionDuration(Duration.ofMillis(-1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("negative");
    }

    @Test
    void zeroDurationIsAllowed() {
        assertThat(ExecutionDuration.ofMillis(0).toMillis()).isZero();
    }
}
