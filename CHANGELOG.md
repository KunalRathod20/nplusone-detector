# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Initial repository structure
- Maven multi-module foundation
- Initial documentation
- GitHub identity (`KunalRathod20`) and environment branch strategy (`dev` / `stage` / `uat` / `main`)
- Framework-independent core domain model in `nplusone-core`
- Hibernate query observation POC in `nplusone-hibernate` with Spring Boot example
- Execution context and query correlation (`OperationId`, `ExecutionContextManager`)
- SQL fingerprinting and normalization (`DefaultSqlNormalizer`, `QueryFingerprinter`)
- N+1 finding and diagnostic domain foundation (`Confidence`, `DiagnosticCode.NPLUSONE_CANDIDATE`)
