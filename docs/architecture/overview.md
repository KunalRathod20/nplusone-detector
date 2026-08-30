# Architecture overview

N+1 Detector is a multi-module Java library. The current repository contains
the module boundaries only. Detection, observation, and dashboard code are not
implemented yet.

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

Future concepts may include:

```text
QueryEvent
QueryFingerprint
QueryExecution
QueryPattern
NPlusOneIssue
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
