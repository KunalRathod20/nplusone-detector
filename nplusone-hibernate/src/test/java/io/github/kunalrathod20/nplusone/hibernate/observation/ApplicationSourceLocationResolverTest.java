package io.github.kunalrathod20.nplusone.hibernate.observation;

import io.github.kunalrathod20.nplusone.domain.SourceLocation;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ApplicationSourceLocationResolverTest {

    private final ApplicationSourceLocationResolver resolver = new ApplicationSourceLocationResolver();

    @Test
    void resolvesFirstApplicationFrame() {
        StackTraceElement[] stackTrace = {
                new StackTraceElement("org.hibernate.sql.exec", "execute", "SqlExec.java", 10),
                new StackTraceElement(
                        "io.github.kunalrathod20.nplusone.example.service.OrderService",
                        "loadOrderProductNames",
                        "OrderService.java",
                        42
                )
        };

        SourceLocation location = resolver.resolve(stackTrace);

        assertThat(location.isKnown()).isTrue();
        assertThat(location.className()).contains("OrderService");
        assertThat(location.methodName()).isEqualTo("loadOrderProductNames");
        assertThat(location.fileName()).isEqualTo("OrderService.java");
        assertThat(location.lineNumber()).isEqualTo(42);
    }

    @Test
    void returnsUnknownWhenOnlyInfrastructureFramesExist() {
        StackTraceElement[] stackTrace = {
                new StackTraceElement("org.hibernate.engine", "execute", "Engine.java", 1),
                new StackTraceElement("org.springframework.data.jpa", "findAll", "Repo.java", 2)
        };

        assertThat(resolver.resolve(stackTrace)).isEqualTo(SourceLocation.unknown());
    }

    @Test
    void skipsObservationInfrastructureFrames() {
        StackTraceElement[] stackTrace = {
                new StackTraceElement(
                        "io.github.kunalrathod20.nplusone.hibernate.observation.HibernateStatementInspector",
                        "inspect",
                        "HibernateStatementInspector.java",
                        30
                ),
                new StackTraceElement(
                        "io.github.kunalrathod20.nplusone.example.service.OrderService",
                        "loadOrderProductNames",
                        "OrderService.java",
                        24
                )
        };

        SourceLocation location = resolver.resolve(stackTrace);

        assertThat(location.methodName()).isEqualTo("loadOrderProductNames");
    }
}
