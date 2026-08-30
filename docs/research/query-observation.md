# Query Observation Research

This document records the investigation performed before implementing the query
observation proof of concept (POC) for N+1 Detector.

Target stack:

- Java 21
- Spring Boot 3.4.x
- Hibernate 6.x (via Spring Data JPA)
- H2 (example application)

The POC goal is to observe Hibernate-issued SQL and convert observations into
framework-independent `QueryExecution` objects in `nplusone-core`.

---

## Mechanisms investigated

| Mechanism | Can observe SQL | Timing | Context | Source location | Overhead | Recommendation |
| --- | --- | --- | --- | --- | --- | --- |
| Hibernate `StatementInspector` | Yes (pre-execution SQL text) | No (pre-execution hook only) | No | Partial (stack trace at inspect time) | Not measured yet | **Selected for POC** |
| Hibernate Statistics | Aggregate counts only | Session-level aggregates | Session scoped | No | Not measured yet | Useful later, not sufficient alone |
| Hibernate event listeners | Entity lifecycle events | Partial | Session scoped | Partial | Not measured yet | Complements SQL observation, not a replacement |
| Hibernate interceptors (legacy) | Limited / deprecated path in Hibernate 6 | Varies | Session scoped | Partial | Not measured yet | Not recommended for new code |
| JDBC / DataSource interception | Yes (executed SQL) | Yes (wrap `Statement`) | Possible with wrappers | Partial | Not measured yet | Strong candidate for production timing |
| datasource-proxy-style wrapping | Yes | Yes | Possible | Partial | Not measured yet | Good future option; extra dependency if library-based |

Capabilities vary by Hibernate version and configuration. Overhead was **not
measured** during this POC.

---

## Selected POC approach

### Primary mechanism: Hibernate `StatementInspector`

Hibernate invokes `StatementInspector.inspect(String sql)` immediately before a
SQL statement is executed. The inspector receives the SQL string Hibernate is
about to run and must return the SQL unchanged.

### Why this mechanism?

- Official Hibernate SPI with stable integration through JPA properties
- Works with Spring Boot via `HibernatePropertiesCustomizer`
- Provides raw SQL text for every Hibernate-issued statement
- Minimal code and no additional runtime dependency for the POC
- Easy to convert observations into `QueryExecution` domain objects

### What it provides

- Raw SQL text (as emitted by Hibernate)
- Observation timestamp (`Instant.now()` at inspect time)
- Partial source location via filtered stack trace capture

### What it does NOT provide (POC limitations)

- Execution duration (inspect runs before execution completes)
- Bound parameter values as JDBC parameters
- Logical operation / request context propagation
- ORM association metadata (entity paths, lazy field names)
- Query fingerprinting or normalization

### Limitations

- Stack traces captured inside Hibernate may not always include the originating
  application method (especially for lazy-loading bytecode paths)
- Source location is best-effort, not guaranteed to be `OrderService.java:42`
- `StatementInspector` must remain fast; expensive work increases ORM overhead
- One inspector instance must be registered with the Hibernate `SessionFactory`

---

## Source location investigation

The POC captures `Thread.currentThread().getStackTrace()` during
`StatementInspector.inspect()` and filters infrastructure frames such as:

```text
java.*
org.hibernate.*
org.springframework.*
com.zaxxer.hikari.*
```

The first remaining frame in application code becomes a `SourceLocation`.

### Findings

- Source resolution works in unit tests with synthetic stack traces
- Integration tests can resolve frames under `io.github.kunalrathod20.nplusone.example.*`
- Lazy-loading paths may produce less useful stacks than repository/service calls
- No source-code reading or bytecode analysis is performed in this phase

---

## Performance considerations

Potential overhead sources:

| Source | POC status |
| --- | --- |
| Stack trace capture | Present in POC |
| Object allocation (`QueryExecution`, lists) | Present in POC |
| Query string storage | Present in POC |
| Synchronization | Avoided (thread-local collector) |
| Collection growth | Thread-local `ArrayList` |

Actual measurements: **Not measured yet**

The POC intentionally avoids async processing, caching, and batching.

---

## Thread safety

The POC uses:

- `ThreadLocalQueryObservationCollector` for per-thread observation storage
- Immutable `QueryExecution` domain objects
- No shared mutable collector state across threads

Assumptions:

- Each request/test thread observes its own queries
- Operation/request scoping is not implemented yet
- Thread-pool workers should call `clear()` or `remove()` after use

---

## Architecture (POC)

```text
Spring Boot Example
        │
        ▼
Hibernate SessionFactory
        │
        ▼
HibernateStatementInspector
        │
        ▼
ObservedQueryFactory
        │
        ▼
QueryExecution
        │
        ▼
nplusone-core
```

Spring Boot auto-configuration for observation is **not** implemented yet.
The example application registers the inspector manually through a
`@Configuration` class.

---

## Next steps (not part of this POC)

1. Evaluate JDBC/DataSource wrapping for execution duration
2. Propagate logical `ExecutionContext` (request/job/test scope)
3. Investigate Hibernate metadata for association-path diagnostics
4. Implement SQL fingerprinting in a separate analysis phase
5. Implement N+1 detection on top of collected `QueryExecution` events
