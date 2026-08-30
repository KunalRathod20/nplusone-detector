package io.github.kunalrathod20.nplusone.example.config;

import io.github.kunalrathod20.nplusone.domain.execution.ExecutionContextManager;
import io.github.kunalrathod20.nplusone.hibernate.observation.HibernateStatementInspector;
import io.github.kunalrathod20.nplusone.hibernate.observation.ObservedOperations;
import io.github.kunalrathod20.nplusone.hibernate.observation.ObservedQueryFactory;
import io.github.kunalrathod20.nplusone.hibernate.observation.QueryObservationCollector;
import io.github.kunalrathod20.nplusone.hibernate.observation.ThreadLocalQueryObservationCollector;
import org.hibernate.cfg.AvailableSettings;
import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QueryObservationConfig {

    @Bean
    ExecutionContextManager executionContextManager() {
        return new ExecutionContextManager();
    }

    @Bean
    QueryObservationCollector queryObservationCollector() {
        return new ThreadLocalQueryObservationCollector();
    }

    @Bean
    ObservedQueryFactory observedQueryFactory(ExecutionContextManager executionContextManager) {
        return new ObservedQueryFactory(executionContextManager);
    }

    @Bean
    ObservedOperations observedOperations(ExecutionContextManager executionContextManager) {
        return new ObservedOperations(executionContextManager);
    }

    @Bean
    HibernateStatementInspector hibernateStatementInspector(
            QueryObservationCollector collector,
            ObservedQueryFactory observedQueryFactory
    ) {
        return new HibernateStatementInspector(collector::record, observedQueryFactory);
    }

    @Bean
    HibernatePropertiesCustomizer hibernateStatementInspectorCustomizer(HibernateStatementInspector inspector) {
        return properties -> properties.put(AvailableSettings.STATEMENT_INSPECTOR, inspector);
    }
}
