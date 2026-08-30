package io.github.kunalrathod20.nplusone.hibernate.observation;

import io.github.kunalrathod20.nplusone.domain.SourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Resolves application source coordinates from a stack trace captured during query observation.
 * <p>
 * Infrastructure frames from Hibernate, Spring, JDBC drivers, and the JDK are filtered out
 * so that diagnostics can point at application code where possible.
 */
public final class ApplicationSourceLocationResolver {

    private final List<String> excludedPackagePrefixes;

    public ApplicationSourceLocationResolver() {
        this(defaultExcludedPrefixes());
    }

    public ApplicationSourceLocationResolver(List<String> excludedPackagePrefixes) {
        this.excludedPackagePrefixes = List.copyOf(Objects.requireNonNull(excludedPackagePrefixes, "excludedPackagePrefixes"));
    }

    /**
     * @param stackTrace stack trace captured at observation time
     * @return the first application frame, or {@link SourceLocation#unknown()} when none is found
     */
    public SourceLocation resolve(StackTraceElement[] stackTrace) {
        if (stackTrace == null || stackTrace.length == 0) {
            return SourceLocation.unknown();
        }

        for (StackTraceElement frame : stackTrace) {
            if (frame == null) {
                continue;
            }
            String className = frame.getClassName();
            if (className == null || isExcluded(className)) {
                continue;
            }
            if (isObservationInfrastructure(className)) {
                continue;
            }
            return toSourceLocation(frame);
        }

        return SourceLocation.unknown();
    }

    private boolean isObservationInfrastructure(String className) {
        return className.startsWith("io.github.kunalrathod20.nplusone.hibernate.observation.");
    }

    private boolean isExcluded(String className) {
        for (String prefix : excludedPackagePrefixes) {
            if (className.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private static SourceLocation toSourceLocation(StackTraceElement frame) {
        String fileName = frame.getFileName();
        int lineNumber = frame.getLineNumber();
        if (lineNumber <= 0 || fileName == null || fileName.isBlank()) {
            return new SourceLocation(frame.getClassName(), frame.getMethodName(), "unknown", 0);
        }
        return new SourceLocation(frame.getClassName(), frame.getMethodName(), fileName, lineNumber);
    }

    private static List<String> defaultExcludedPrefixes() {
        List<String> prefixes = new ArrayList<>();
        prefixes.add("java.");
        prefixes.add("jdk.");
        prefixes.add("sun.");
        prefixes.add("javax.");
        prefixes.add("jakarta.");
        prefixes.add("org.hibernate.");
        prefixes.add("org.springframework.");
        prefixes.add("org.h2.");
        prefixes.add("com.zaxxer.hikari.");
        prefixes.add("org.junit.");
        prefixes.add("org.assertj.");
        prefixes.add("net.bytebuddy.");
        prefixes.add("org.mockito.");
        prefixes.add("org.apache.maven.");
        return List.copyOf(prefixes);
    }
}
