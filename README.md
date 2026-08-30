# N+1 Detector

> A developer-focused Java library for detecting, diagnosing, and understanding N+1 database query problems.

![Java](https://img.shields.io/badge/Java-21-blue)
![Maven](https://img.shields.io/badge/build-Maven-C71A36)
![License](https://img.shields.io/badge/license-MIT-green)
![Version](https://img.shields.io/badge/version-0.1.0--SNAPSHOT-lightgrey)

```text
🚧 Early Development

This project is currently in the architecture and implementation phase.
The detection engine and dashboard are not yet production-ready.
APIs may change.
```

**Repository:** [github.com/KunalRathod20/nplusone-detector](https://github.com/KunalRathod20/nplusone-detector)  
**Maven groupId:** `io.github.kunalrathod20.nplusone` (not yet published to Maven Central)

---

## Why this project exists

N+1 query problems are common in JPA/Hibernate applications, but they are often hard to spot during everyday development. The application still returns correct data, so the issue may only become visible later as latency, connection pool pressure, or database load increases.

Existing tools can help, but they often stop at query counts, repeated SQL, or generic tracing. **N+1 Detector** is being built to focus on a narrower, developer-oriented goal:

> Make N+1 problems understandable in application terms — what happened, why it happened, where it started, how severe it is, and whether a fix actually worked.

The project targets Spring Boot + Hibernate/JPA applications first, while keeping the analysis core framework-independent.

---

## The N+1 problem

An N+1 query problem happens when code loads a parent result set with one query, then issues an additional query for each row.

```text
Load 100 orders

1 query:
SELECT * FROM orders

Then:

100 queries:
SELECT * FROM product WHERE id = ?

Total:
101 queries
```

In the classic case:

```text
1 + N = N+1
```

where `N` is the number of parent rows.

### Why this matters

N+1 patterns can lead to:

- unnecessary database round trips
- increased latency
- connection pool pressure
- higher database load
- poor scalability as data size grows

The application logic may still be correct. The performance problem comes from how data is loaded.

---

## Intended developer experience

The goal is a local, developer-first workflow:

```text
Add dependency
      ↓
Run application
      ↓
Use application normally
      ↓
Library observes database activity
      ↓
N+1 pattern detected
      ↓
Open local dashboard/report
      ↓
Understand the problem
      ↓
Fix the code
      ↓
Verify improvement
```

**Planned** local dashboard URL:

```text
http://localhost:9091/nplusone
```

The dashboard, detection engine, and reports are **not implemented yet**. The repository currently contains the multi-module foundation, documentation, and CI only.

---

## Existing solutions

N+1-related problems are not new, and several categories of tools already help developers.

| Category | What it solves | What it does well | Where this project aims to differ |
| --- | --- | --- | --- |
| JPA/Hibernate N+1 detectors | Runtime or test-time detection of repeated queries | Practical detection in Spring/Hibernate apps | Focus on causal explanation, amplification, and fix verification rather than detection alone |
| Hibernate statistics / logging | Visibility into session-level SQL activity | Built-in, low setup | Not specialized for N+1 diagnosis or developer-friendly reports |
| Query-count testing libraries | Fail tests when too many queries run | Useful CI guardrails | Often assert counts without explaining scaling behavior or verifying a specific fix |
| OpenTelemetry / tracing | Distributed observability and request tracing | Broad platform support | General-purpose telemetry, not specialized N+1 diagnosis |
| APM / observability platforms | Production monitoring, latency, throughput | Strong production visibility | Usually not optimized for local ORM-level N+1 explanation |
| SQL logging / profiling tools | Raw SQL visibility | Easy to adopt | Require manual interpretation of repeated SQL patterns |
| Spring/Hibernate developer tooling | Framework diagnostics and mapping analysis | Deep framework integration | Often static analysis or broad optimization rather than runtime N+1 workflow |

Capabilities vary by tool and version. This project is not trying to replace those categories. It is trying to combine useful baseline detection with stronger developer diagnostics.

Representative open-source examples in this space include tools such as [JPlusOne](https://github.com/adgadev/jplusone), [jpa-nplus1-detector](https://github.com/jeyongsong/jpa-nplus1-detector), [query-guard-spring-boot-starter](https://github.com/PoojithaIrosha/query-guard-spring-boot-starter), and [spring-boot-insights](https://github.com/nishithsai00/spring-boot-insights). Commercial tools such as Hypersistence Optimizer also address Hibernate/JPA performance issues from a different angle.

---

## High-level comparison

This is a **high-level comparison**, not an exhaustive feature matrix. Capabilities vary by tool and version.

| Capability | Existing solutions | N+1 Detector |
| --- | --- | --- |
| Detect repeated SQL | Common | Planned |
| Query counting | Common | Planned |
| N+1 detection | Common | Planned |
| Stack / source information | Available in some tools | Planned |
| Local developer report | Available in some tools | Planned |
| Query fingerprinting | Available in some tools | Done (`DefaultSqlNormalizer`, `QueryFingerprinter`) |
| N+1 causal path | Varies | Key focus |
| Nested N+1 amplification | Limited / varies | Key focus |
| Query complexity / scaling analysis | Not the standard focus | Key focus |
| N+1 fix verification | Varies | Key focus |
| Developer-first local workflow | Varies | Key focus |

---

## What we have in common

This project intentionally shares functionality with existing tools. These are foundational capabilities, not claimed as unique:

```text
✓ Query observation
✓ Query counting
✓ SQL pattern analysis
✓ N+1 detection
✓ Stack trace / source context
✓ Developer reports
✓ Test-time detection
```

These capabilities are not claimed as unique. They are baseline requirements for a useful developer-oriented N+1 tool.

---

## What we are trying to do differently

Compared with many existing solutions, this project focuses on making N+1 problems easier to **understand**, **measure**, and **verify**.

### 1. Causal N+1 path

A primary design focus is explaining how application behavior leads to repeated SQL:

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
Entity access
    ↓
Lazy association
    ↓
Repeated SQL
```

The goal is to answer not only **what** query repeated, but **how** application behavior caused it.

### 2. Nested N+1 / query amplification

Another focus is making nested database work visible:

```text
Orders × 100
    ↓
Products × 10
    ↓
Categories × 3
```

Potential amplification:

```text
100 × 10 × 3
```

The goal is to treat related repeated work as part of a larger amplification pattern, rather than only flagging isolated repeated queries.

### 3. Query complexity / scaling analysis

Instead of reporting only:

```text
101 queries
```

the tool should eventually reason about scaling behavior:

```text
10 records   → 11 queries
100 records  → 101 queries
1000 records → 1001 queries
```

and report something like:

```text
Detected scaling behavior:

O(N)

Expected:
O(1)

Risk:
Query count grows with entity count.
```

The goal is to help developers understand the **scaling behavior** behind an N+1 problem.

### 4. N+1 fix verification

The intended workflow includes before/after comparison:

```text
BEFORE

Queries: 101
N+1: YES


Developer changes fetch strategy


AFTER

Queries: 2
N+1: NO

Improvement:
98%
```

The purpose is to help developers verify that a change actually resolved the N+1 problem, rather than only telling them that one existed. This is broader than a generic "query count must be below N" assertion.

---

## Developer workflow

The following workflow describes the **intended** experience. Most steps are not implemented yet.

### Step 1 — Add dependency

Maven:

```xml
<dependency>
    <groupId>io.github.kunalrathod20.nplusone</groupId>
    <artifactId>nplusone-spring-boot</artifactId>
    <version>TBD</version>
</dependency>
```

Gradle:

```gradle
implementation 'io.github.kunalrathod20.nplusone:nplusone-spring-boot:TBD'
```

Artifacts are not yet published to Maven Central.

### Step 2 — Start application

```bash
mvn spring-boot:run
```

### Step 3 — Use application

```text
GET /orders
```

### Step 4 — Open dashboard

```text
http://localhost:9091/nplusone
```

**Planned functionality.**

### Step 5 — Investigate

Example future report:

```text
N+1 QUERY DETECTED

Endpoint:
GET /orders

Parent query:
SELECT * FROM orders

Repeated query:
SELECT * FROM product WHERE id = ?

Executions:
100

Total queries:
101

Possible source:
OrderService.java:42

Possible cause:
Lazy association accessed inside iteration.
```

### Step 6 — Fix and verify

```text
Before:
101 queries

After:
2 queries

Status:
N+1 RESOLVED
```

---

## Example future report

The following is an **example of planned diagnostic output**, not current behavior.

```text
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        N+1 QUERY DETECTED
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Endpoint:
GET /orders

Parent:
OrderRepository.findAll()

Parent rows:
100

Repeated operation:
Order.product

SQL:
SELECT *
FROM product
WHERE id = ?

Executions:
100

Total queries:
101

Scaling:
O(N)

Amplification:
100x

Possible cause:
Lazy association accessed while iterating
over the parent collection.

Source:
OrderService.java:42

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Potential improvement
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Possible approaches:
• JOIN FETCH
• @EntityGraph
• Batch fetching
• DTO projection

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```

---

## Architecture

```text
                    Application
                         │
                         ▼
              Spring / Hibernate
                         │
                         ▼
                 Query Observation
                         │
                         ▼
                   Query Events
                         │
                         ▼
                  N+1 Core Engine
                         │
              ┌──────────┼──────────┐
              ▼          ▼          ▼
          Pattern     Causality   Scaling
          Analysis    Analysis    Analysis
              │          │          │
              └──────────┼──────────┘
                         ▼
                    Diagnostics
                         │
                         ▼
                   Local Dashboard
```

### Modules

| Module | Responsibility | Status |
| --- | --- | --- |
| `nplusone-core` | Framework-independent domain and analysis layer | Structure only |
| `nplusone-hibernate` | Hibernate/JPA query observation | Structure only |
| `nplusone-spring-boot` | Spring Boot configuration and auto-configuration | Structure only |
| `nplusone-dashboard` | Local developer dashboard | Structure only |
| `examples/spring-boot-example` | Demonstration application | Structure only |

`nplusone-core` must remain independent of Spring, Hibernate, JPA, OpenTelemetry, and servlet/web APIs. Integrations live in sibling modules.

See [docs/architecture/overview.md](docs/architecture/overview.md) for module boundaries.

---

## Why not just use OpenTelemetry?

OpenTelemetry is valuable for observability, tracing, and production telemetry. This project is not a replacement for it.

```text
OpenTelemetry
    ↓
Observability / telemetry / tracing

N+1 Detector
    ↓
Developer-focused ORM query diagnosis
```

OpenTelemetry may eventually become an optional integration, but the primary focus is local N+1 diagnosis during development.

---

## What this library is NOT

```text
This project is not:

❌ A database
❌ An ORM
❌ A replacement for Hibernate
❌ A tracing platform
❌ An APM platform
❌ A database monitoring platform
❌ A caching framework
❌ A query optimizer
```

It is a **developer-focused N+1 diagnosis and analysis tool**.

---

## Design principles

### Developer first

The output should answer:

- What happened?
- Why did it happen?
- Where did it happen?
- How bad is it?
- How can I verify the fix?

### Local-first

Prefer local development and diagnostics. Basic functionality should not require a cloud service.

### Framework-independent core

Keep framework dependencies outside `nplusone-core`.

### Low overhead

The detector runs alongside application code, so runtime overhead matters.

### Actionable diagnostics

Prefer:

```text
N+1 detected
→ caused by Order.product lazy loading
→ triggered from OrderService.java:42
→ 101 queries
→ O(N) scaling
```

over a message that only says `N+1 detected`.

---

## Current status

| Area | Status |
| --- | --- |
| Multi-module Maven structure | Done |
| Documentation and CI | Done |
| Domain model | Done (`nplusone-core`) |
| Query event model | Done (`QueryExecution`) |
| Query observation | POC (`nplusone-hibernate` + example app) |
| Execution context / query correlation | Done (`ExecutionContextManager`, `OperationId`) |
| N+1 detection engine | Not started |
| Diagnostics | Not started |
| Hibernate integration | Not started |
| Spring Boot integration | Not started |
| Local dashboard | Not started |
| Maven Central release | Not started |

The repository foundation, core domain model, and query observation POC are in place.
N+1 detection, diagnostics rendering, Spring Boot auto-configuration, and the dashboard are still ahead.

---

## Roadmap

### Foundation

- [x] Repository setup
- [x] Core domain model
- [x] Query event model
- [x] Query observation POC
- [x] Execution context / query correlation
- [x] SQL fingerprinting / normalization
- [x] Detection domain foundation

### Detection

- [ ] Query grouping
- [ ] Repetition analysis
- [ ] N+1 detection engine
- [ ] False-positive handling

### Diagnostics

- [ ] Stack / source context
- [ ] Causal path analysis
- [ ] Query amplification
- [ ] Nested N+1 analysis

### Developer experience

- [ ] Local dashboard
- [ ] Query reports
- [ ] Before / after comparison
- [ ] Fix verification

### Integrations

- [ ] Hibernate
- [ ] Spring Boot
- [ ] Optional OpenTelemetry integration

### Quality

- [ ] Unit tests
- [ ] Integration tests
- [ ] Concurrency tests
- [ ] Performance benchmarks
- [ ] Documentation
- [ ] Maven Central release

---

## Building from source

Requirements:

- Java 21
- Maven 3.9+

```bash
git clone https://github.com/KunalRathod20/nplusone-detector.git
cd nplusone-detector
mvn clean verify
```

---

## Contributing

Contributions are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md) for setup, branch strategy, and pull request expectations. Please also read the [Code of Conduct](CODE_OF_CONDUCT.md).

### Branch strategy

| Branch | Purpose |
| --- | --- |
| `dev` | Active development (default PR target) |
| `stage` | Staging integration |
| `uat` | User acceptance testing |
| `main` | Production / release line |

```text
feature/*  →  PR  →  dev  →  stage  →  uat  →  main
```

---

## License

This project is licensed under the [MIT License](LICENSE).
