package io.github.kunalrathod20.nplusone.domain.diagnostic;

import io.github.kunalrathod20.nplusone.domain.finding.NPlusOneFinding;
import io.github.kunalrathod20.nplusone.domain.finding.Severity;

import java.util.Objects;
import java.util.UUID;

/**
 * Developer-facing interpretation of an analysis result.
 * <p>
 * Diagnostics explain what was observed. They do not perform detection themselves.
 */
public final class Diagnostic {

    private final UUID diagnosticId;
    private final DiagnosticCode code;
    private final String message;
    private final Severity severity;
    private final UUID relatedFindingId;

    public Diagnostic(
            UUID diagnosticId,
            DiagnosticCode code,
            String message,
            Severity severity,
            UUID relatedFindingId
    ) {
        this.diagnosticId = Objects.requireNonNull(diagnosticId, "diagnosticId");
        this.code = Objects.requireNonNull(code, "code");
        this.message = requireNonBlank(message, "message");
        this.severity = Objects.requireNonNull(severity, "severity");
        this.relatedFindingId = relatedFindingId;
    }

    public Diagnostic(UUID diagnosticId, DiagnosticCode code, String message, Severity severity) {
        this(diagnosticId, code, message, severity, null);
    }

    /**
     * Creates a diagnostic that references an {@link NPlusOneFinding}.
     */
    public static Diagnostic forFinding(UUID diagnosticId, NPlusOneFinding finding, String message) {
        Objects.requireNonNull(finding, "finding");
        return new Diagnostic(
                diagnosticId,
                DiagnosticCode.NPLUSONE_CANDIDATE,
                message,
                finding.severity(),
                finding.findingId()
        );
    }

    public UUID diagnosticId() {
        return diagnosticId;
    }

    public DiagnosticCode code() {
        return code;
    }

    public String message() {
        return message;
    }

    public Severity severity() {
        return severity;
    }

    /**
     * @return linked finding identifier when this diagnostic refers to a specific finding
     */
    public UUID relatedFindingId() {
        return relatedFindingId;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Diagnostic that)) {
            return false;
        }
        return diagnosticId.equals(that.diagnosticId);
    }

    @Override
    public int hashCode() {
        return diagnosticId.hashCode();
    }

    private static String requireNonBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName);
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }
}
