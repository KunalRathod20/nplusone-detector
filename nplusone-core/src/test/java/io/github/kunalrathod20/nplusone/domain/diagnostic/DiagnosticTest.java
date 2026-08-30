package io.github.kunalrathod20.nplusone.domain.diagnostic;

import io.github.kunalrathod20.nplusone.domain.QueryCount;
import io.github.kunalrathod20.nplusone.domain.finding.Confidence;
import io.github.kunalrathod20.nplusone.domain.finding.NPlusOneFinding;
import io.github.kunalrathod20.nplusone.domain.finding.Severity;
import io.github.kunalrathod20.nplusone.domain.query.QueryFingerprint;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DiagnosticTest {

    private static final QueryFingerprint PARENT = QueryFingerprint.of("select * from orders");
    private static final QueryFingerprint CHILD = QueryFingerprint.of("select * from product where id = ?");

    @Test
    void createsDiagnostic() {
        UUID findingId = UUID.randomUUID();
        Diagnostic diagnostic = new Diagnostic(
                UUID.randomUUID(),
                DiagnosticCode.NPLUSONE_CANDIDATE,
                "Repeated product query detected during order load",
                Severity.HIGH,
                findingId
        );

        assertThat(diagnostic.code()).isEqualTo(DiagnosticCode.NPLUSONE_CANDIDATE);
        assertThat(diagnostic.relatedFindingId()).isEqualTo(findingId);
    }

    @Test
    void createsDiagnosticFromFinding() {
        UUID findingId = UUID.randomUUID();
        NPlusOneFinding finding = NPlusOneFinding.builder(findingId)
                .parentFingerprint(PARENT)
                .repeatedFingerprint(CHILD)
                .parentScopeCount(QueryCount.of(3))
                .repeatedExecutionCount(QueryCount.of(3))
                .confidence(Confidence.MEDIUM)
                .severity(Severity.HIGH)
                .build();

        Diagnostic diagnostic = Diagnostic.forFinding(
                UUID.randomUUID(),
                finding,
                "Repeated product query pattern observed"
        );

        assertThat(diagnostic.code()).isEqualTo(DiagnosticCode.NPLUSONE_CANDIDATE);
        assertThat(diagnostic.relatedFindingId()).isEqualTo(findingId);
        assertThat(diagnostic.severity()).isEqualTo(Severity.HIGH);
    }

    @Test
    void allowsDiagnosticWithoutRelatedFinding() {
        Diagnostic diagnostic = new Diagnostic(
                UUID.randomUUID(),
                DiagnosticCode.NPLUSONE_CANDIDATE,
                "Repeated query detected",
                Severity.MEDIUM
        );

        assertThat(diagnostic.relatedFindingId()).isNull();
    }

    @Test
    void rejectsBlankMessage() {
        assertThatThrownBy(() -> new Diagnostic(
                UUID.randomUUID(),
                DiagnosticCode.NPLUSONE_CANDIDATE,
                " ",
                Severity.LOW
        )).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("message");
    }

    @Test
    void diagnosticCodeEqualityIsStable() {
        assertThat(DiagnosticCode.NPLUSONE_CANDIDATE).isEqualTo(DiagnosticCode.valueOf("NPLUSONE_CANDIDATE"));
    }

    @Test
    void equalityIsBasedOnDiagnosticId() {
        UUID id = UUID.randomUUID();
        Diagnostic left = new Diagnostic(id, DiagnosticCode.NPLUSONE_CANDIDATE, "one", Severity.LOW);
        Diagnostic right = new Diagnostic(id, DiagnosticCode.NPLUSONE_CANDIDATE, "two", Severity.HIGH);

        assertThat(left).isEqualTo(right);
    }
}
