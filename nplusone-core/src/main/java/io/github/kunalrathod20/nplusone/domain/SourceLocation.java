package io.github.kunalrathod20.nplusone.domain;

/**
 * Application source coordinates associated with a query or finding.
 * <p>
 * Integrations may populate this from stack traces or framework metadata.
 * When source information is unavailable, use {@link #unknown()}.
 */
public record SourceLocation(
        String className,
        String methodName,
        String fileName,
        int lineNumber
) {

    private static final SourceLocation UNKNOWN =
            new SourceLocation(null, null, null, 0);

    public SourceLocation {
        if (lineNumber < 0) {
            throw new IllegalArgumentException("lineNumber cannot be negative: " + lineNumber);
        }
        if (lineNumber > 0) {
            requireNonBlank(fileName, "fileName");
        }
    }

    /**
     * @return a sentinel location when source metadata is not available
     */
    public static SourceLocation unknown() {
        return UNKNOWN;
    }

    /**
     * @return {@code true} when at least a file and line number are known
     */
    public boolean isKnown() {
        return lineNumber > 0;
    }

    @Override
    public String toString() {
        if (!isKnown()) {
            return "unknown";
        }
        if (fileName != null && !fileName.isBlank()) {
            return fileName + ":" + lineNumber;
        }
        return "line " + lineNumber;
    }

    private static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank when lineNumber is set");
        }
    }
}
