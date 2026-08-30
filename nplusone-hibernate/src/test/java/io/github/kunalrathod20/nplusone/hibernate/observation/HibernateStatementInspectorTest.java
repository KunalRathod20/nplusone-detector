package io.github.kunalrathod20.nplusone.hibernate.observation;

import io.github.kunalrathod20.nplusone.domain.execution.ExecutionContextManager;
import io.github.kunalrathod20.nplusone.domain.query.QueryExecution;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class HibernateStatementInspectorTest {

    @Test
    void forwardsObservedSqlToObserver() {
        List<QueryExecution> observed = new ArrayList<>();
        ExecutionContextManager manager = new ExecutionContextManager();
        HibernateStatementInspector inspector = new HibernateStatementInspector(
                observed::add,
                new ObservedQueryFactory(manager)
        );

        String returned = inspector.inspect("select * from orders");

        assertThat(returned).isEqualTo("select * from orders");
        assertThat(observed).hasSize(1);
        assertThat(observed.getFirst().sql()).isEqualTo("select * from orders");
        assertThat(observed.getFirst().isScoped()).isFalse();
    }

    @Test
    void ignoresBlankSql() {
        List<QueryExecution> observed = new ArrayList<>();
        HibernateStatementInspector inspector = new HibernateStatementInspector(
                observed::add,
                new ObservedQueryFactory(new ExecutionContextManager())
        );

        inspector.inspect(" ");
        inspector.inspect(null);

        assertThat(observed).isEmpty();
    }
}
