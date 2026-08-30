# Architecture overview

N+1 Detector is a multi-module Java library. The repository foundation and
framework-independent core domain model are in place. Detection, observation,
and dashboard code are not implemented yet.

## Intended runtime flow

```text
Application
     │
     ▼
Integration Layer
     │
     ▼
Query Events
     │
     ▼
Core Analyzer
     │
     ▼
Diagnostics
     │
     ▼
Developer Dashboard
```

## Modules

### nplusone-core

Framework-independent domain and analysis layer.

Implemented domain types:

```text
SourceLocation
ExecutionDuration
QueryCount
ExecutionContext
QueryFingerprint
QueryExecution
QueryGroup
NPlusOneFinding
Diagnostic
```

This module must not depend on:

- Spring
- Hibernate
- Jakarta Persistence
- OpenTelemetry
- servlet APIs
- web frameworks

The Maven Enforcer plugin bans those dependency groups in this module.

### nplusone-hibernate

Future Hibernate/JPA integration.

Intended flow:

```text
Hibernate
   ↓
query observation
   ↓
core analysis
```

Depends on `nplusone-core`. Hibernate libraries will be added when observation
is implemented.

### nplusone-spring-boot

Future Spring Boot integration.

This module will eventually provide developer-friendly configuration and
auto-configuration. It currently depends on `nplusone-hibernate` because the
first supported stack is Spring Boot + Hibernate/JPA.

It does not pull in Spring Boot dependencies yet.

### nplusone-dashboard

Future local developer dashboard.

Planned local URL:

```text
http://localhost:9091/nplusone
```

Depends on `nplusone-core` only. The dashboard should render diagnostics
without requiring Hibernate or Spring Boot on its compile classpath.

### examples/spring-boot-example

Future demonstration application.

Depends on `nplusone-spring-boot`. This module is skipped for Maven deploy
because it is not part of the library publication set.

## Dependency direction

```text
nplusone-core
      ▲
      │
nplusone-hibernate          nplusone-dashboard
      ▲                            ▲
      │                            │
nplusone-spring-boot               │
      ▲                            │
      │                            │
examples/spring-boot-example       │
```

Not every module depends on every other module:

- Core never depends on integrations.
- Hibernate observes persistence and converts events for core.
- Spring Boot configures integrations.
- Dashboard displays diagnostics from core.
- The example application consumes the Spring Boot module.

## Package naming

```text
io.github.kunalrathod20.nplusone
```

GitHub repository: `https://github.com/KunalRathod20/nplusone-detector`

## Core domain model

The core domain lives under `io.github.kunalrathod20.nplusone.domain` and
represents database query activity without coupling to Hibernate, Spring, or
JDBC.

```text
ExecutionContext
      │
      ▼
QueryExecution ──► QueryFingerprint
      │                    │
      └──────────► QueryGroup
                           │
                           ▼
                   NPlusOneFinding
                           │
                           ▼
                      Diagnostic
```

### Value objects

| Type | Role |
| --- | --- |
| `QueryFingerprint` | Structural identity of a query pattern, independent of parameter values |
| `SourceLocation` | Application source coordinates (class, method, file, line) |
| `ExecutionDuration` | Non-negative elapsed time for one query execution |
| `QueryCount` | Non-negative count used for rows, executions, and totals |

### Execution model

`ExecutionContext` identifies a logical operation (HTTP request, job, test, and
so on) without assuming a web stack. `QueryExecution` is a single observed
query event. Its identity is `executionId`, not SQL text. Raw SQL is stored as
observed; normalization and fingerprinting are adapter/analysis concerns.

`QueryGroup` aggregates executions that share a fingerprint. Grouping algorithms
are not implemented in the core yet.

### Findings and diagnostics

`NPlusOneFinding` captures **candidate evidence** that an observed query pattern
may represent an N+1 issue. It is not proof of an ORM relationship. The type
stores parent and repeated fingerprints, analysis-derived scope counts, optional
operation context, optional representative `QueryExecution`, `Confidence`,
and `Severity`.

`Diagnostic` is structured developer-facing output linked to a finding through
`relatedFindingId` and identified by `DiagnosticCode`.

Detection, query grouping, repetition analysis, causal-path analysis, and fix
verification are future phases built on top of this model.

## N+1 detection domain

The detection **domain foundation** exists in `nplusone-core`. The analysis
engine does not.

```text
QueryExecution
      ↓
Future Analysis Engine
      ↓
NPlusOneFinding
      ↓
Diagnostic
```

| Type | Role |
| --- | --- |
| `NPlusOneFinding` | Candidate evidence of a repeated parent/child query pattern |
| `Confidence` | Strength of evidence (not a probability) |
| `Severity` | Potential impact if the finding reflects a real problem |
| `DiagnosticCode` | Stable diagnostic identifier (`NPLUSONE_CANDIDATE`) |
| `Diagnostic` | Human-readable interpretation linked to a finding |

See [docs/research/nplusone-detection.md](../research/nplusone-detection.md) for
semantics and limitations.

## Query observation (POC)

Query observation is implemented as a **proof of concept** in `nplusone-hibernate`
and exercised by `examples/spring-boot-example`.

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

### POC components

| Component | Module | Role |
| --- | --- | --- |
| `HibernateStatementInspector` | `nplusone-hibernate` | Hibernate SPI hook that receives SQL |
| `ObservedQueryFactory` | `nplusone-hibernate` | Converts raw observations into `QueryExecution` |
| `ApplicationSourceLocationResolver` | `nplusone-hibernate` | Filters stack traces to application frames |
| `QueryObserver` | `nplusone-hibernate` | Callback interface for observed executions |
| `ThreadLocalQueryObservationCollector` | `nplusone-hibernate` | Per-thread POC storage |
| `QueryObservationConfig` | example app | Registers the inspector with Spring Boot JPA |

### POC limitations

- No N+1 detection
- No execution duration (StatementInspector is pre-execution)
- No Spring Boot auto-configuration module yet

See [docs/research/query-observation.md](../research/query-observation.md) for
mechanism comparison and source-location investigation notes.

## Query fingerprinting and normalization

Raw SQL remains available on `QueryExecution.sql()`. Structural identity is
derived separately through normalization in `nplusone-core`.

```text
Raw SQL
   ↓
SqlNormalizer
   ↓
Normalized SQL
   ↓
QueryFingerprint
   ↓
Future QueryGroup
   ↓
Future N+1 Detection
```

### Components

| Component | Module | Role |
| --- | --- | --- |
| `SqlNormalizer` | `nplusone-core` | Normalizes raw SQL into a structural shape |
| `DefaultSqlNormalizer` | `nplusone-core` | Dependency-free tokenizer implementation |
| `QueryFingerprinter` | `nplusone-core` | Produces deterministic `QueryFingerprint` values |
| `ObservedQueryFactory` | `nplusone-hibernate` | Invokes fingerprinting while building `QueryExecution` |

Fingerprinting identifies structurally similar queries. It does **not** determine
whether a pattern is an N+1 problem.

When normalization fails, observation continues and `QueryExecution.fingerprint()`
is `null`.

See [docs/research/query-fingerprinting.md](../research/query-fingerprinting.md)
for policy decisions and limitations.

## Execution context and query correlation

Logical operations are represented by immutable `ExecutionContext` values
identified by `OperationId`. `ExecutionContextManager` binds the active context
to the current thread for the duration of an `ExecutionScope`.

```text
Logical Operation
       │
       ▼
ExecutionContext (OperationId)
       │
       ├── QueryExecution
       ├── QueryExecution
       └── QueryExecution
```

### Lifecycle

```text
ExecutionContext.begin(...)
      ↓
manager.open(context)
      ↓
HibernateStatementInspector
      ↓
ObservedQueryFactory (reads current context)
      ↓
QueryExecution with OperationId
      ↓
scope.close() → ThreadLocal cleared
```

### Thread safety

- One active scope per thread
- Nested scopes are rejected
- Each `QueryExecution` stores the context snapshot at observation time
- `ThreadLocalQueryObservationCollector` stores queries per thread and supports
  `observationsFor(OperationId)`

### Unscoped queries

When no execution scope is active, `QueryExecution.executionContext()` is
`null`. This is explicit — queries are not assigned to a global default
operation.

See [docs/research/execution-context.md](../research/execution-context.md) for
approach comparison and async limitations.
