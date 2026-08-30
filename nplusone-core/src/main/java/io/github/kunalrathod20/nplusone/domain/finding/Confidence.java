package io.github.kunalrathod20.nplusone.domain.finding;

/**
 * Strength of the evidence supporting an {@link NPlusOneFinding}.
 * <p>
 * Confidence communicates how strongly the observed data suggests an N+1
 * pattern. It is not a probability and does not claim proof.
 */
public enum Confidence {

    /**
     * A repeated query pattern was observed, but contextual evidence is limited.
     * For example, low repetition, missing operation scope, or weak linkage
     * between the candidate parent and repeated fingerprints.
     */
    LOW,

    /**
     * A repeated fingerprint occurs multiple times within one logical operation
     * and is plausibly related to a distinct parent fingerprint.
     */
    MEDIUM,

    /**
     * Multiple independent signals support the N+1 interpretation, such as high
     * repetition within a scoped operation, distinct parent/repeated fingerprints,
     * and an application source location.
     */
    HIGH
}
