package io.github.kunalrathod20.nplusone.domain.finding;

/**
 * Relative impact of a detected issue if the finding reflects a real N+1 problem.
 * <p>
 * Severity is independent from {@link Confidence}. A finding may be highly
 * confident but low severity when repetition is small, or high severity with
 * only medium confidence when the observed cost could be significant.
 */
public enum Severity {

    /**
     * Limited repetition or low expected query amplification.
     */
    LOW,

    /**
     * Noticeable repetition that may affect performance under normal load.
     */
    MEDIUM,

    /**
     * Large repetition or query amplification that is likely to cause
     * significant performance impact.
     */
    HIGH
}
