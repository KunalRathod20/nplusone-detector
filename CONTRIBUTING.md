# Contributing to N+1 Detector

Thank you for considering a contribution. This project is in early development; the repository foundation exists, but the detection engine is not implemented yet.

## Getting started

1. Fork the repository.
2. Clone your fork:

   ```bash
   git clone https://github.com/KunalRathod20/nplusone-detector.git
   cd nplusone-detector
   ```

3. Create a feature branch from `dev`.

## Branch strategy

Long-lived branches map to environments:

| Branch | Purpose |
| --- | --- |
| `dev` | Active development and default PR target |
| `stage` | Staging integration |
| `uat` | User acceptance testing |
| `main` | Production / release line |

Promotion path:

```text
feature/<short-description>  →  PR into dev  →  stage  →  uat  →  main
```

- Do day-to-day work on `feature/*` branches cut from `dev`.
- Open pull requests into `dev` by default.
- Promote `dev` → `stage` → `uat` → `main` with PRs (or controlled merges) rather than committing directly to environment branches when possible.
- Keep environment branches green; CI runs on `dev`, `stage`, `uat`, and `main`.

## Requirements

- **Java 21** (the compiler release is `21`)
- **Maven 3.9+**

Confirm locally:

```bash
java -version
mvn -version
```

## Building and testing

From the repository root:

```bash
mvn clean verify
```

That compiles every module, runs tests, and generates JaCoCo coverage reports.

To run tests for a single module:

```bash
mvn -pl nplusone-core test
```

## Code quality

- Keep `nplusone-core` free of Spring, Hibernate, JPA, OpenTelemetry, and servlet APIs.
- Prefer clear names over comments that restate the code.
- Do not add placeholder implementations, unused abstractions, or TODO-only classes.
- Follow `.editorconfig` (UTF-8, LF, 4 spaces for Java, 2 spaces for YAML/XML/JSON).
- Add tests for new behavior. Use JUnit 5, AssertJ, and Mockito where they help.

## Issues

When reporting an issue, include:

- what you expected
- what happened
- Java and Maven versions
- a minimal reproduction if you have one

Search existing issues before opening a new one.

## Pull requests

- Keep pull requests focused on one change.
- Describe the problem and the approach in the PR body.
- Include tests when behavior changes.
- Do not mix unrelated refactors with feature work.
- Make sure `mvn verify` passes before requesting review.

## Commits

- Write concise commit messages that explain why the change exists.
- Prefer one logical change per commit when practical.
- Do not commit secrets, credentials, IDE metadata, or `target/` output.

## Security

Do not open a public issue for a security vulnerability. See [SECURITY.md](SECURITY.md).

## License

By contributing, you agree that your contributions will be licensed under the [MIT License](LICENSE).
