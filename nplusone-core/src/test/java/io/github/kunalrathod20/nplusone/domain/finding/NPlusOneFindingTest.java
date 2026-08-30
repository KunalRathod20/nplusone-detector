package io.github.kunalrathod20.nplusone.domain.finding;

import io.github.kunalrathod20.nplusone.domain.QueryCount;
import io.github.kunalrathod20.nplusone.domain.SourceLocation;
import io.github.kunalrathod20.nplusone.domain.query.QueryFingerprint;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NPlusOneFindingTest {

    private static final QueryFingerprint PARENT = QueryFingerprint.of("select * from orders");
    private static final QueryFingerprint CHILD = QueryFingerprint.of("select * from product where id = ?");

    @Test
    void createsFinding() {
        NPlusOneFinding finding = new NPlusOneFinding(
                UUID.randomUUID(),
                PARENT,
                CHILD,
                QueryCount.of(100),
                QueryCount.of(100),
                new SourceLocation("com.example.OrderService", "getOrders", "OrderService.java", 42),
                null,
                Severity.HIGH
        );

        assertThat(finding.parentRowCount().value()).isEqualTo(100);
        assertThat(finding.repeatedExecutionCount().value()).isEqualTo(100);
        assertThat(finding.totalQueryCount().value()).isEqualTo(101);
        assertThat(finding.sourceLocation().isKnown()).isTrue();
    }

    @Test
    void defaultsSourceLocationToUnknown() {
        NPlusOneFinding finding = new NPlusOneFinding(
                UUID.randomUUID(),
                PARENT,
                CHILD,
                QueryCount.of(10),
                QueryCount.of(10),
                null,
                null,
                Severity.MEDIUM
        );

        assertThat(finding.sourceLocation()).isEqualTo(SourceLocation.unknown());
    }

    @Test
    void rejectsIdenticalFingerprints() {
        assertThatThrownBy(() -> new NPlusOneFinding(
                UUID.randomUUID(),
                PARENT,
                PARENT,
                QueryCount.of(10),
                QueryCount.of(10),
                null,
                null,
                Severity.LOW
        )).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must differ");
    }

    @Test
    void requiresAtLeastTwoRepeatedExecutions() {
        assertThatThrownBy(() -> new NPlusOneFinding(
                UUID.randomUUID(),
                PARENT,
                CHILD,
                QueryCount.of(10),
                QueryCount.of(1),
                null,
                null,
                Severity.LOW
        )).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("repeatedExecutionCount");
    }

    @Test
    void requiresPositiveParentRowCount() {
        assertThatThrownBy(() -> new NPlusOneFinding(
                UUID.randomUUID(),
                PARENT,
                CHILD,
                QueryCount.zero(),
                QueryCount.of(2),
                null,
                null,
                Severity.LOW
        )).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("parentRowCount");
    }

    @Test
    void equalityIsBasedOnFindingId() {
        UUID id = UUID.randomUUID();
        NPlusOneFinding left = new NPlusOneFinding(id, PARENT, CHILD, QueryCount.of(2), QueryCount.of(2), null, null, Severity.LOW);
        NPlusOneFinding right = new NPlusOneFinding(id, PARENT, CHILD, QueryCount.of(3), QueryCount.of(3), null, null, Severity.HIGH);

        assertThat(left).isEqualTo(right);
    }
}
