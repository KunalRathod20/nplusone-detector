package io.github.kunalrathod20.nplusone.domain.diagnostic;

import io.github.kunalrathod20.nplusone.domain.finding.Severity;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DiagnosticTest {

    @Test
    void createsDiagnostic() {
        UUID findingId = UUID.randomUUID();
        Diagnostic diagnostic = new Diagnostic(
                UUID.randomUUID(),
                DiagnosticCode.NPLUSONE_DETECTED,
                "Repeated product query detected during order load",
                Severity.HIGH,
                findingId
        );

        assertThat(diagnostic.code()).isEqualTo(DiagnosticCode.NPLUSONE_DETECTED);
        assertThat(diagnostic.relatedFindingId()).isEqualTo(findingId);
    }

    @Test
    void allowsDiagnosticWithoutRelatedFinding() {
        Diagnostic diagnostic = new Diagnostic(
                UUID.randomUUID(),
                DiagnosticCode.NPLUSONE_DETECTED,
                "Repeated query detected",
                Severity.MEDIUM
        );

        assertThat(diagnostic.relatedFindingId()).isNull();
    }

    @Test
    void rejectsBlankMessage() {
        assertThatThrownBy(() -> new Diagnostic(
                UUID.randomUUID(),
                DiagnosticCode.NPLUSONE_DETECTED,
                " ",
                Severity.LOW
        )).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("message");
    }

    @Test
    void equalityIsBasedOnDiagnosticId() {
        UUID id = UUID.randomUUID();
        Diagnostic left = new Diagnostic(id, DiagnosticCode.NPLUSONE_DETECTED, "one", Severity.LOW);
        Diagnostic right = new Diagnostic(id, DiagnosticCode.NPLUSONE_DETECTED, "two", Severity.HIGH);

        assertThat(left).isEqualTo(right);
    }
}
