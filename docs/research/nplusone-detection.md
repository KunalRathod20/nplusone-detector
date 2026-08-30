# N+1 Detection Domain Research

This document records domain decisions for the N+1 detection foundation in
`nplusone-core`. It covers this PR only; the analysis engine is not implemented
yet.

---

## Finding semantics

`NPlusOneFinding` represents **evidence that an observed query pattern may
represent an N+1 problem**. It is a candidate interpretation, not proof.

The core currently lacks:

- ORM association metadata
- bound parameter values
- query duration
- measured database row counts

Therefore a finding:

- does **not** name parent/child entities or associations
- does **not** claim an exact ORM relationship
- stores **fingerprints** interpreted as parent and repeated query patterns
- stores `parentScopeCount` as an **analysis-derived estimate**, not a measured row count

---

## Confidence

`Confidence` communicates how strongly the observed data supports the N+1
interpretation. It is **not** a percentage or statistical probability.

| Level | Meaning (based on currently available evidence) |
| --- | --- |
| `LOW` | Repeated pattern exists but contextual evidence is weak (for example low repetition, missing operation scope, or weak parent/repeated linkage) |
| `MEDIUM` | Repeated fingerprint occurs multiple times within one logical operation and is plausibly related to a distinct parent fingerprint |
| `HIGH` | Multiple independent signals support the interpretation (for example high repetition within a scoped operation, distinct fingerprints, and application source location) |

Future analyzers assign confidence from observable signals only. Levels must not
claim evidence the library does not collect.

---

## Severity

`Severity` is **independent from confidence**.

| Concept | Question |
| --- | --- |
| Confidence | How strong is the evidence that this is an N+1 pattern? |
| Severity | How problematic could this pattern be if it is real? |

Severity is **not** a direct mapping of repetition count. A future analyzer may
assign high severity for large repetition even when confidence is medium, or low
severity when repetition is small but confidence is high.

---

## DiagnosticCode

`DiagnosticCode.NPLUSONE_CANDIDATE` is a stable identifier for downstream
consumers (dashboard, IDE integrations, logging). Human-readable `Diagnostic`
messages may change without breaking consumers that depend on the code.

Only one code is introduced in this PR because no other diagnostic categories
exist yet.

---

## Diagnostic model

`Diagnostic` is the developer-facing interpretation of a finding. It references a
finding through `relatedFindingId` and can be created via
`Diagnostic.forFinding(...)`.

Diagnostics do not contain presentation-layer fields (JSON shapes, dashboard rows,
HTTP response types).

---

## Current limitations

The domain foundation is intentionally conservative:

```text
No ORM association metadata
No bound parameter values
No query duration
No measured row counts
No detection algorithm
```

The next phases will add query grouping, repetition analysis, and the analyzer that
produces `NPlusOneFinding` instances from `QueryExecution` data.

---

## Future flow

```text
QueryExecution
      ↓
Future Analysis Engine (not implemented)
      ↓
NPlusOneFinding
      ↓
Diagnostic
```
