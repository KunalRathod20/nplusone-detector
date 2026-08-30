# Execution Context Research

This document records the investigation performed before implementing execution
context and query correlation in N+1 Detector.

---

## Problem

Query observation alone produces a flat list of SQL executions. Future N+1
analysis requires grouping queries that belong to the same logical operation
while keeping unrelated operations separate.

---

## Approaches investigated

| Approach | Framework independent | HTTP | Background jobs | Async / thread changes | Complexity | Recommendation |
| --- | --- | --- | --- | --- | --- | --- |
| A — ThreadLocal scope | Yes | Yes (when entry point sets scope) | Yes | No automatic propagation | Low | **Selected for this phase** |
| B — Explicit context passing | Yes | Yes | Yes | Yes (caller propagates) | Medium | Useful API complement, not sole mechanism |
| C — Spring request scope | No | Yes | No | Servlet-thread bound | Low in Spring only | Integration-layer concern only |
| C — Spring filter/interceptor | No | Yes | No | HTTP-thread bound | Low in Spring only | Future `nplusone-spring-boot` helper |
| E — OpenTelemetry context | Yes (as integration) | Yes | Yes | Better async story | High | Future optional enrichment, not core dependency |

Performance: **Not measured**

---

## Decision

### Selected mechanism

**ThreadLocal execution scope** managed by `ExecutionContextManager` in
`nplusone-core`.

### Reason

- Framework-independent and works for tests, jobs, CLI, and HTTP entry points
- Small API surface: `ExecutionContext.begin(...)`, `ExecutionScope`, `OperationId`
- Fits the existing thread-bound Hibernate `StatementInspector` model
- Immutable `OperationId` is stored on each `QueryExecution` at observation time
- Explicit lifecycle via try-with-resources reduces context leaks

### Nested scopes

**Nested scopes are forbidden** on the same thread.

Rationale: N+1 analysis needs one correlation boundary per logical operation.
Allowing nested scopes would split queries across child scopes and complicate
future detection. Sub-methods should not open new scopes unless they represent
a genuinely separate logical operation.

---

## Lifecycle

```text
BEGIN
  ↓
ExecutionContextManager.open(context)
  ↓
ACTIVE (ThreadLocal)
  ↓
queries observed with OperationId
  ↓
ExecutionScope.close()
  ↓
context cleared
```

Unscoped queries (no active context) remain represented with
`executionContext == null` on `QueryExecution`.

---

## Async limitations

### Current support

Synchronous, thread-bound execution.

### Not supported yet

```text
Thread A: Operation 1
    ↓
async task on Thread B
    ↓
queries lose Operation 1 unless manually propagated
```

Plain `ThreadLocal` does not propagate across:

- `ExecutorService` tasks
- `@Async` methods
- reactive pipelines (`Mono` / `Flux`)
- message-driven consumers that hop threads

### Future consideration

- Executor wrappers that capture and restore execution context
- Optional OpenTelemetry span linkage without making OTel mandatory
- Spring `TaskDecorator` integration in `nplusone-spring-boot`

---

## Performance considerations

Potential overhead sources (not measured):

| Source | Notes |
| --- | --- |
| UUID generation | One `OperationId` per logical operation |
| ThreadLocal access | Per query observation lookup |
| Context lookup | `ExecutionContextSource.current()` in factory |
| `QueryExecution` allocation | One per observed query |
| Collector list growth | Per-thread `ArrayList` append |

---

## Future extension

Spring HTTP filters and OpenTelemetry integrations can **set** the same
`ExecutionContextManager` scope at request boundaries without changing the core
abstraction:

```text
HTTP Filter (future)
      ↓
ExecutionContextManager.open(...)
      ↓
Hibernate StatementInspector
      ↓
QueryExecution.operationId()
```

The core remains usable without Spring or OpenTelemetry.
