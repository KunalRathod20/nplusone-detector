# Spring Boot example

Minimal Spring Boot + JPA + H2 application used to exercise the query observation POC.

## Run

```bash
mvn -pl examples/spring-boot-example spring-boot:run
```

## Query observation POC

The example registers `HibernateStatementInspector` through Spring Boot JPA
configuration. Observed queries are stored as `QueryExecution` objects in a
thread-local collector.

`OrderService.loadOrderProductNames()` intentionally triggers a classic lazy-loading
N+1 pattern so observation can be verified in tests. N+1 detection is not
implemented.

## Tests

```bash
mvn -pl examples/spring-boot-example test
```
