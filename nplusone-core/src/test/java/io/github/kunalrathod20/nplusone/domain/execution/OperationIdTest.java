package io.github.kunalrathod20.nplusone.domain.execution;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OperationIdTest {

    @Test
    void generatesUniqueIds() {
        OperationId first = OperationId.generate();
        OperationId second = OperationId.generate();

        assertThat(first).isNotEqualTo(second);
    }

    @Test
    void createsFromUuid() {
        UUID uuid = UUID.randomUUID();

        assertThat(OperationId.of(uuid).value()).isEqualTo(uuid);
    }

    @Test
    void createsFromString() {
        UUID uuid = UUID.randomUUID();

        assertThat(OperationId.of(uuid.toString()).value()).isEqualTo(uuid);
    }

    @Test
    void rejectsNullValue() {
        assertThatThrownBy(() -> new OperationId(null))
                .isInstanceOf(NullPointerException.class);
    }
}
