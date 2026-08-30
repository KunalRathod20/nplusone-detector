package io.github.kunalrathod20.nplusone.domain.query.normalization;

import io.github.kunalrathod20.nplusone.domain.query.NormalizationResult;
import io.github.kunalrathod20.nplusone.domain.query.QueryFingerprinter;
import io.github.kunalrathod20.nplusone.domain.query.QueryFingerprint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class DefaultSqlNormalizerTest {

    private DefaultSqlNormalizer normalizer;
    private QueryFingerprinter fingerprinter;

    @BeforeEach
    void setUp() {
        normalizer = new DefaultSqlNormalizer();
        fingerprinter = new QueryFingerprinter(normalizer);
    }

    @Nested
    class NumericLiterals {

        @Test
        void replacesIntegerLiteralsWithPlaceholder() {
            assertThat(normalize("SELECT * FROM product WHERE id = 1"))
                    .isEqualTo("select * from product where id = ?");
            assertThat(normalize("SELECT * FROM product WHERE id = 2"))
                    .isEqualTo("select * from product where id = ?");
        }

        @Test
        void replacesDecimalLiteralsWithPlaceholder() {
            assertThat(normalize("SELECT * FROM product WHERE price > 10.5"))
                    .isEqualTo("select * from product where price > ?");
            assertThat(normalize("SELECT * FROM product WHERE price > 20.75"))
                    .isEqualTo("select * from product where price > ?");
        }

        @ParameterizedTest
        @CsvSource({
                "SELECT * FROM product WHERE id = 1, SELECT * FROM product WHERE id = 999999",
                "SELECT * FROM product WHERE id = 2, SELECT * FROM product WHERE id = 42"
        })
        void changingOnlyNumericLiteralsProducesSameFingerprint(String leftSql, String rightSql) {
            assertThat(fingerprint(leftSql)).isEqualTo(fingerprint(rightSql));
        }
    }

    @Nested
    class StringLiterals {

        @Test
        void replacesStringLiteralsWithPlaceholder() {
            assertThat(normalize("SELECT * FROM customer WHERE name = 'John'"))
                    .isEqualTo("select * from customer where name = ?");
            assertThat(normalize("SELECT * FROM customer WHERE name = 'Kunal'"))
                    .isEqualTo("select * from customer where name = ?");
        }

        @Test
        void preservesSpacesInsideStringLiteralsBeforeReplacement() {
            assertThat(normalize("SELECT * FROM customer WHERE name = 'hello world'"))
                    .isEqualTo("select * from customer where name = ?");
        }

        @Test
        void handlesEscapedSingleQuotes() {
            assertThat(normalize("SELECT * FROM customer WHERE name = 'O''Brien'"))
                    .isEqualTo("select * from customer where name = ?");
        }
    }

    @Nested
    class StructuralDifferences {

        @Test
        void differentColumnsProduceDifferentFingerprints() {
            QueryFingerprint idQuery = fingerprint("SELECT * FROM product WHERE id = 1");
            QueryFingerprint nameQuery = fingerprint("SELECT * FROM product WHERE name = 'Alice'");

            assertThat(idQuery).isNotEqualTo(nameQuery);
        }

        @Test
        void differentTablesProduceDifferentFingerprints() {
            QueryFingerprint productQuery = fingerprint("SELECT * FROM product WHERE id = 1");
            QueryFingerprint customerQuery = fingerprint("SELECT * FROM customer WHERE id = 1");

            assertThat(productQuery).isNotEqualTo(customerQuery);
        }

        @Test
        void differentOperatorsProduceDifferentFingerprints() {
            assertThat(fingerprint("SELECT * FROM product WHERE id = 1"))
                    .isNotEqualTo(fingerprint("SELECT * FROM product WHERE id > 1"));
            assertThat(fingerprint("SELECT * FROM product WHERE id = 1"))
                    .isNotEqualTo(fingerprint("SELECT * FROM product WHERE id < 1"));
        }
    }

    @Nested
    class InClauses {

        @Test
        void preservesInListArity() {
            assertThat(normalize("SELECT * FROM product WHERE id IN (1, 2, 3)"))
                    .isEqualTo("select * from product where id in (?, ?, ?)");
            assertThat(normalize("SELECT * FROM product WHERE id IN (4, 5)"))
                    .isEqualTo("select * from product where id in (?, ?)");
        }

        @Test
        void differentInListSizesProduceDifferentFingerprints() {
            assertThat(fingerprint("SELECT * FROM product WHERE id IN (1, 2, 3)"))
                    .isNotEqualTo(fingerprint("SELECT * FROM product WHERE id IN (4, 5)"));
        }

        @Test
        void sameInListArityWithDifferentValuesProducesSameFingerprint() {
            assertThat(fingerprint("SELECT * FROM product WHERE id IN (1, 2, 3)"))
                    .isEqualTo(fingerprint("SELECT * FROM product WHERE id IN (4, 5, 6)"));
        }
    }

    @Nested
    class NullSemantics {

        @Test
        void preservesIsNull() {
            assertThat(normalize("SELECT * FROM product WHERE name IS NULL"))
                    .isEqualTo("select * from product where name is null");
        }

        @Test
        void preservesIsNotNull() {
            assertThat(normalize("SELECT * FROM product WHERE name IS NOT NULL"))
                    .isEqualTo("select * from product where name is not null");
        }

        @Test
        void doesNotCollapseEqualityWithNullIntoIsNull() {
            QueryFingerprint isNull = fingerprint("SELECT * FROM product WHERE name IS NULL");
            QueryFingerprint equalsNull = fingerprint("SELECT * FROM product WHERE name = NULL");

            assertThat(isNull).isNotEqualTo(equalsNull);
            assertThat(normalize("SELECT * FROM product WHERE name = NULL"))
                    .isEqualTo("select * from product where name = null");
        }
    }

    @Nested
    class Formatting {

        @Test
        void collapsesWhitespaceDifferences() {
            String compact = "SELECT * FROM product WHERE id = 1";
            String formatted = """
                    SELECT  *
                    FROM product
                    WHERE id = 1
                    """;

            assertThat(fingerprint(compact)).isEqualTo(fingerprint(formatted));
        }

        @Test
        void normalizesKeywordCase() {
            assertThat(fingerprint("SELECT * FROM product WHERE id = 1"))
                    .isEqualTo(fingerprint("select * from product where id = 2"));
        }
    }

    @Nested
    class Comments {

        @Test
        void ignoresLineComments() {
            String withComment = """
                    SELECT *
                    FROM product
                    WHERE id = 1 -- product lookup
                    """;

            assertThat(fingerprint(withComment))
                    .isEqualTo(fingerprint("SELECT * FROM product WHERE id = 2"));
        }

        @Test
        void ignoresBlockComments() {
            String withComment = "SELECT /* header */ * FROM product WHERE id = 1";

            assertThat(fingerprint(withComment))
                    .isEqualTo(fingerprint("SELECT * FROM product WHERE id = 2"));
        }
    }

    @Nested
    class PreparedStatements {

        @Test
        void preservesExistingPlaceholders() {
            assertThat(normalize("SELECT * FROM product WHERE id = ?"))
                    .isEqualTo("select * from product where id = ?");
        }

        @Test
        void matchesLiteralQueriesToPreparedShape() {
            assertThat(fingerprint("SELECT * FROM product WHERE id = 1"))
                    .isEqualTo(fingerprint("SELECT * FROM product WHERE id = ?"));
        }
    }

    @Nested
    class InvalidInput {

        @Test
        void rejectsNullSql() {
            NormalizationResult result = normalizer.normalize(null);

            assertThat(result.success()).isFalse();
            assertThat(result.failureReason()).contains("null");
        }

        @Test
        void rejectsBlankSql() {
            NormalizationResult result = normalizer.normalize("   ");

            assertThat(result.success()).isFalse();
        }

        @Test
        void failsOnUnclosedStringLiteral() {
            NormalizationResult result = normalizer.normalize("SELECT * FROM product WHERE name = 'open");

            assertThat(result.success()).isFalse();
            assertThat(result.failureReason()).contains("unclosed");
        }

        @Test
        void fingerprinterReturnsEmptyWhenNormalizationFails() {
            assertThat(fingerprinter.fingerprint("SELECT * FROM product WHERE name = 'open")).isEmpty();
        }
    }

    @Nested
    class Determinism {

        @Test
        void producesStableFingerprintsAcrossCalls() {
            QueryFingerprint first = fingerprint("SELECT * FROM product WHERE id = 1");
            QueryFingerprint second = fingerprint("SELECT * FROM product WHERE id = 2");

            assertThat(first).isEqualTo(second);
            assertThat(first.value()).isEqualTo("select * from product where id = ?");
        }
    }

    private String normalize(String sql) {
        NormalizationResult result = normalizer.normalize(sql);
        assertThat(result.success()).isTrue();
        return result.normalizedSql();
    }

    private QueryFingerprint fingerprint(String sql) {
        return fingerprinter.fingerprint(sql).orElseThrow();
    }
}
