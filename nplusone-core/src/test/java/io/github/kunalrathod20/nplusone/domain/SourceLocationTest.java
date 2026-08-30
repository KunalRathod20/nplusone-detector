package io.github.kunalrathod20.nplusone.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SourceLocationTest {

    @Test
    void createsKnownLocation() {
        SourceLocation location = new SourceLocation(
                "com.example.OrderService",
                "getOrders",
                "OrderService.java",
                42
        );

        assertThat(location.isKnown()).isTrue();
        assertThat(location.toString()).isEqualTo("OrderService.java:42");
    }

    @Test
    void unknownLocationIsNotKnown() {
        SourceLocation location = SourceLocation.unknown();

        assertThat(location.isKnown()).isFalse();
        assertThat(location.toString()).isEqualTo("unknown");
    }

    @Test
    void rejectsNegativeLineNumber() {
        assertThatThrownBy(() -> new SourceLocation("com.example.A", "m", "A.java", -1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("lineNumber");
    }

    @Test
    void requiresFileNameWhenLineNumberIsSet() {
        assertThatThrownBy(() -> new SourceLocation("com.example.A", "m", " ", 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("fileName");
    }

    @Test
    void equalKnownLocationsAreEqual() {
        SourceLocation left = new SourceLocation("com.example.A", "m", "A.java", 10);
        SourceLocation right = new SourceLocation("com.example.A", "m", "A.java", 10);

        assertThat(left).isEqualTo(right);
    }
}
