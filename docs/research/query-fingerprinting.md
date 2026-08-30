# Query Fingerprinting Research

This document records the investigation performed before implementing SQL
normalization and query fingerprinting in N+1 Detector.

---

## Problem

Future N+1 analysis must group structurally identical query patterns such as:

```text
SELECT * FROM product WHERE id = 1
SELECT * FROM product WHERE id = 2
SELECT * FROM product WHERE id = 3
```

without treating them as unrelated queries, while still distinguishing queries
that differ in table, column, or operator structure.

---

## Approaches investigated

| Approach | Advantages | Disadvantages | Dependency impact |
| --- | --- | --- | --- |
| Custom normalization | Framework-independent, small, predictable | Incomplete dialect coverage | None |
| Tokenization | Good balance of accuracy and control | Requires careful lexer design | None |
| Full SQL parser | Strong structural understanding | Heavy, dialect-specific, larger API surface | High |
| Existing SQL parsing libraries (e.g. JSqlParser) | Faster to prototype | Dialect assumptions, transitive dependencies, upgrade risk | Medium–High |
| Hibernate-provided SQL information | Already close to application semantics | Couples normalization to Hibernate, unavailable for JDBC-only paths | Hibernate-only |

Performance: **Not measured**

---

## Selected approach

**Custom tokenizer-based normalization** implemented by `DefaultSqlNormalizer` in
`nplusone-core`.

### Reason

- Keeps `nplusone-core` dependency-free
- Produces deterministic normalized SQL suitable for direct fingerprint equality
- Works on raw SQL emitted by Hibernate/JDBC without requiring a parser grammar
  for every dialect
- Failures can be handled without breaking the host application

### Fingerprint identity

**Option A — normalized SQL as identity** was selected.

`QueryFingerprint.value()` is the normalized SQL string. A separate hash is
unnecessary because:

- equality is meaningful for debugging
- memory overhead is acceptable at this stage
- no cryptographic guarantees are required

---

## Normalization policy

### Literal replacement

| Input kind | Normalized form |
| --- | --- |
| Integer literals | `?` |
| Decimal literals | `?` |
| String literals | `?` |
| Hex literals | `?` |
| Existing JDBC `?` placeholders | preserved |

### NULL semantics

`IS NULL` and `IS NOT NULL` are preserved as keywords.

`WHERE name = NULL` and `WHERE name IS NULL` produce **different** fingerprints.

The `NULL` keyword is not treated as a replaceable literal.

### IN clauses

Each literal in an `IN` list becomes its own placeholder. Arity is preserved:

```text
WHERE id IN (1, 2, 3) -> where id in (?, ?, ?)
WHERE id IN (4, 5)   -> where id in (?, ?)
```

Therefore `IN (1,2,3)` and `IN (4,5)` produce **different** fingerprints.

Rationale: list arity is part of the structural shape. Future analysis can
still detect repeated single-parameter lookups without relying on variable-size
`IN` lists.

### Whitespace and formatting

Whitespace is collapsed to single spaces. Formatting differences do not change
the fingerprint.

### Case sensitivity

Unquoted keywords and identifiers are lowercased. This avoids false distinctions
such as `SELECT` vs `select`.

Quoted identifiers (`"Product"`, `` `product` ``) are normalized to lowercase
content for fingerprinting consistency.

### Comments

Line (`--`) and block (`/* */`) comments are removed before fingerprinting.
Comments do not identify a different query shape.

### Prepared statements

SQL that already contains `?` placeholders remains stable. Literal queries are
normalized to the same shape as their prepared equivalent when possible.

---

## SQL dialect concerns

The first implementation targets common JDBC/Hibernate-generated SQL for
PostgreSQL, MySQL/MariaDB, H2, and similar ANSI-ish dialects.

Known limitations:

- positional parameters such as `$1` are not normalized yet
- named parameters such as `:id` are not normalized yet
- vendor-specific grammar extensions may not normalize correctly
- invalid or severely malformed SQL returns an unfingerprinted result

The `SqlNormalizer` interface provides a future extension point for
dialect-specific normalizers without rewriting the analysis engine.

---

## Where fingerprinting happens

Fingerprinting is performed in `ObservedQueryFactory` via an injected
`QueryFingerprinter` from `nplusone-core`.

```text
HibernateStatementInspector
        ↓
ObservedQueryFactory
        ↓
QueryFingerprinter (core)
        ↓
QueryExecution (raw SQL + fingerprint)
```

### Why at observation time

- Fingerprints are immediately available to collectors and future analyzers
- SQL parsing remains outside the Hibernate SPI hook
- Normalization cost is paid once per observed query

`StatementInspector` itself contains no parsing logic.

---

## Error handling

When normalization fails:

- the host application continues executing
- raw SQL is preserved on `QueryExecution`
- `fingerprint()` is `null`
- `hasFingerprint()` is `false`

The library does **not** throw from the observation path for malformed SQL.

---

## Performance considerations

Possible overhead per observed query:

- token scan of SQL text
- `StringBuilder` allocation
- normalized string retention inside `QueryFingerprint`

Performance benchmark: **not yet performed**

---

## Important distinction

Fingerprinting identifies structurally similar queries. It does **not** determine
whether a query pattern is an N+1 problem.

---

## Future extensions

- dialect-specific `SqlNormalizer` implementations
- Spring/OpenTelemetry metadata enrichment without changing `QueryFingerprint`
- optional hash-based identity if normalized SQL becomes too large for memory
- executor/reactive wrappers that fingerprint during analysis instead of
  observation if profiling shows observation-time cost is too high
