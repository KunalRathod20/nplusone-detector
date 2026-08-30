package io.github.kunalrathod20.nplusone.domain.query;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QueryFingerprintTest {

    @Test
    void createsFingerprint() {
        QueryFingerprint fingerprint = QueryFingerprint.of("select * from product where id = ?");

        assertThat(fingerprint.value()).isEqualTo("select * from product where id = ?");
    }

    @Test
    void rejectsBlankFingerprint() {
        assertThatThrownBy(() -> QueryFingerprint.of(" "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("blank");
    }

    @Test
    void equalValuesAreEqual() {
        QueryFingerprint left = QueryFingerprint.of("fp-1");
        QueryFingerprint right = QueryFingerprint.of("fp-1");

        assertThat(left).isEqualTo(right);
    }

    @Test
    void differentValuesAreNotEqual() {
        QueryFingerprint left = QueryFingerprint.of("fp-1");
        QueryFingerprint right = QueryFingerprint.of("fp-2");

        assertThat(left).isNotEqualTo(right);
    }
}
