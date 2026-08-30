package io.github.kunalrathod20.nplusone.domain.finding;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ConfidenceTest {

    @Test
    void exposesDocumentedLevels() {
        assertThat(Confidence.values()).containsExactly(Confidence.LOW, Confidence.MEDIUM, Confidence.HIGH);
    }
}
