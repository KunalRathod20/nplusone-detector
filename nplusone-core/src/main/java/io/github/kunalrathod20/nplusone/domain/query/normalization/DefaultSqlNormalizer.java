package io.github.kunalrathod20.nplusone.domain.query.normalization;

import io.github.kunalrathod20.nplusone.domain.query.NormalizationResult;
import io.github.kunalrathod20.nplusone.domain.query.SqlNormalizer;

import java.util.Locale;

/**
 * Tokenizer-based SQL normalizer for common JDBC/Hibernate-generated SQL shapes.
 * <p>
 * This implementation is intentionally dependency-free and dialect-agnostic at
 * the cost of incomplete coverage for advanced or vendor-specific syntax.
 */
public final class DefaultSqlNormalizer implements SqlNormalizer {

    @Override
    public NormalizationResult normalize(String sql) {
        if (sql == null) {
            return NormalizationResult.failure("sql must not be null");
        }
        if (sql.isBlank()) {
            return NormalizationResult.failure("sql must not be blank");
        }

        try {
            String normalized = normalizeInternal(sql.trim());
            if (normalized.isBlank()) {
                return NormalizationResult.failure("normalization produced blank SQL");
            }
            return NormalizationResult.success(normalized);
        } catch (IllegalStateException exception) {
            return NormalizationResult.failure(exception.getMessage());
        }
    }

    private String normalizeInternal(String sql) {
        StringBuilder out = new StringBuilder(sql.length());
        int index = 0;
        boolean pendingSpace = false;

        while (index < sql.length()) {
            char current = sql.charAt(index);

            if (Character.isWhitespace(current)) {
                pendingSpace = true;
                index++;
                continue;
            }

            if (pendingSpace && !out.isEmpty()) {
                out.append(' ');
                pendingSpace = false;
            }

            if (current == '-' && startsWith(sql, index, "--")) {
                index = skipLineComment(sql, index + 2);
                pendingSpace = !out.isEmpty();
                continue;
            }

            if (current == '/' && startsWith(sql, index, "/*")) {
                index = skipBlockComment(sql, index + 2);
                pendingSpace = !out.isEmpty();
                continue;
            }

            if (current == '\'') {
                out.append('?');
                index = skipStringLiteral(sql, index);
                continue;
            }

            if (current == '"') {
                index = appendQuotedIdentifier(sql, index, out);
                continue;
            }

            if (current == '`') {
                index = appendBacktickIdentifier(sql, index, out);
                continue;
            }

            if (current == '?' ) {
                out.append('?');
                index++;
                continue;
            }

            if (isNationalStringPrefix(sql, index)) {
                out.append('?');
                index = skipNationalStringLiteral(sql, index);
                continue;
            }

            if (isHexLiteralStart(sql, index)) {
                out.append('?');
                index = skipHexLiteral(sql, index);
                continue;
            }

            if (isNumberStart(sql, index)) {
                out.append('?');
                index = skipNumberLiteral(sql, index);
                continue;
            }

            if (isIdentifierStart(current)) {
                String word = readWord(sql, index);
                out.append(word.toLowerCase(Locale.ROOT));
                index += word.length();
                continue;
            }

            out.append(current);
            index++;
        }

        return collapseWhitespace(out.toString());
    }

    private static String collapseWhitespace(String value) {
        return value.trim().replaceAll(" +", " ");
    }

    private static int skipLineComment(String sql, int index) {
        while (index < sql.length() && sql.charAt(index) != '\n') {
            index++;
        }
        return index;
    }

    private static int skipBlockComment(String sql, int index) {
        while (index + 1 < sql.length()) {
            if (sql.charAt(index) == '*' && sql.charAt(index + 1) == '/') {
                return index + 2;
            }
            index++;
        }
        throw new IllegalStateException("unclosed block comment");
    }

    private static int skipStringLiteral(String sql, int start) {
        int index = start + 1;
        while (index < sql.length()) {
            char current = sql.charAt(index);
            if (current == '\'') {
                if (index + 1 < sql.length() && sql.charAt(index + 1) == '\'') {
                    index += 2;
                    continue;
                }
                return index + 1;
            }
            index++;
        }
        throw new IllegalStateException("unclosed string literal");
    }

    private static int skipNationalStringLiteral(String sql, int start) {
        int index = start + 2;
        while (index < sql.length()) {
            char current = sql.charAt(index);
            if (current == '\'') {
                if (index + 1 < sql.length() && sql.charAt(index + 1) == '\'') {
                    index += 2;
                    continue;
                }
                return index + 1;
            }
            index++;
        }
        throw new IllegalStateException("unclosed national string literal");
    }

    private static int appendQuotedIdentifier(String sql, int start, StringBuilder out) {
        int index = start + 1;
        StringBuilder identifier = new StringBuilder();
        while (index < sql.length()) {
            char current = sql.charAt(index);
            if (current == '"') {
                if (index + 1 < sql.length() && sql.charAt(index + 1) == '"') {
                    identifier.append('"');
                    index += 2;
                    continue;
                }
                out.append('"').append(identifier.toString().toLowerCase(Locale.ROOT)).append('"');
                return index + 1;
            }
            identifier.append(current);
            index++;
        }
        throw new IllegalStateException("unclosed quoted identifier");
    }

    private static int appendBacktickIdentifier(String sql, int start, StringBuilder out) {
        int index = start + 1;
        StringBuilder identifier = new StringBuilder();
        while (index < sql.length()) {
            char current = sql.charAt(index);
            if (current == '`') {
                out.append('`').append(identifier.toString().toLowerCase(Locale.ROOT)).append('`');
                return index + 1;
            }
            identifier.append(current);
            index++;
        }
        throw new IllegalStateException("unclosed backtick identifier");
    }

    private static boolean isNationalStringPrefix(String sql, int index) {
        if (index + 1 >= sql.length()) {
            return false;
        }
        char prefix = Character.toLowerCase(sql.charAt(index));
        return prefix == 'n' && sql.charAt(index + 1) == '\'';
    }

    private static boolean isHexLiteralStart(String sql, int index) {
        return startsWith(sql, index, "0x") || startsWith(sql, index, "0X");
    }

    private static int skipHexLiteral(String sql, int index) {
        index += 2;
        if (index >= sql.length() || !isHexDigit(sql.charAt(index))) {
            throw new IllegalStateException("invalid hexadecimal literal");
        }
        while (index < sql.length() && isHexDigit(sql.charAt(index))) {
            index++;
        }
        return index;
    }

    private static boolean isNumberStart(String sql, int index) {
        char current = sql.charAt(index);
        if (current == '+' || current == '-') {
            return index + 1 < sql.length() && (Character.isDigit(sql.charAt(index + 1))
                    || sql.charAt(index + 1) == '.');
        }
        if (current == '.') {
            return index + 1 < sql.length() && Character.isDigit(sql.charAt(index + 1));
        }
        return Character.isDigit(current);
    }

    private static int skipNumberLiteral(String sql, int index) {
        if (sql.charAt(index) == '+' || sql.charAt(index) == '-') {
            index++;
        }

        index = skipDigits(sql, index);

        if (index < sql.length() && sql.charAt(index) == '.') {
            index++;
            index = skipDigits(sql, index);
        }

        if (index < sql.length() && matchesExponent(sql, index)) {
            index++;
            if (index < sql.length() && (sql.charAt(index) == '+' || sql.charAt(index) == '-')) {
                index++;
            }
            if (index >= sql.length() || !Character.isDigit(sql.charAt(index))) {
                throw new IllegalStateException("invalid numeric exponent");
            }
            index = skipDigits(sql, index);
        }

        return index;
    }

    private static int skipDigits(String sql, int index) {
        int start = index;
        while (index < sql.length() && Character.isDigit(sql.charAt(index))) {
            index++;
        }
        if (index == start) {
            throw new IllegalStateException("invalid numeric literal");
        }
        return index;
    }

    private static boolean matchesExponent(String sql, int index) {
        char current = Character.toLowerCase(sql.charAt(index));
        return current == 'e';
    }

    private static boolean isIdentifierStart(char current) {
        return Character.isLetter(current) || current == '_';
    }

    private static String readWord(String sql, int start) {
        int index = start + 1;
        while (index < sql.length()) {
            char current = sql.charAt(index);
            if (Character.isLetterOrDigit(current) || current == '_' || current == '$') {
                index++;
                continue;
            }
            break;
        }
        return sql.substring(start, index);
    }

    private static boolean startsWith(String sql, int index, String prefix) {
        if (index + prefix.length() > sql.length()) {
            return false;
        }
        return sql.regionMatches(index, prefix, 0, prefix.length());
    }

    private static boolean isHexDigit(char current) {
        return Character.digit(current, 16) >= 0;
    }
}
