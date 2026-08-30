package io.github.kunalrathod20.nplusone.domain.diagnostic;

/**
 * Stable identifier for a diagnostic category.
 * <p>
 * Downstream consumers should depend on these codes rather than human-readable
 * messages, which may evolve independently.
 */
public enum DiagnosticCode {

    /**
     * Evidence suggests a repeated query pattern that may represent an N+1 issue.
     */
    NPLUSONE_CANDIDATE
}
