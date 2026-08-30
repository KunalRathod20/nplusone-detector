package io.github.kunalrathod20.nplusone.domain.execution;

/**
 * Describes the kind of logical operation that triggered database activity.
 * <p>
 * The core does not assume HTTP; the same model supports jobs, consumers, and tests.
 */
public enum ContextKind {
    HTTP_REQUEST,
    BACKGROUND_JOB,
    MESSAGE_CONSUMER,
    SCHEDULED_TASK,
    TEST,
    CLI,
    UNKNOWN
}
