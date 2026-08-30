package io.github.kunalrathod20.nplusone.domain.query;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class QueryFingerprinterTest {

    private final QueryFingerprinter fingerprinter = new QueryFingerprinter();

    @Test
    void fingerprintsNormalizedSql() {
        QueryFingerprint fingerprint = fingerprinter.fingerprint("SELECT * FROM product WHERE id = 1").orElseThrow();

        assertThat(fingerprint.normalizedSql()).isEqualTo("select * from product where id = ?");
    }

    @Test
    void returnsEmptyWhenNormalizationFails() {
        assertThat(fingerprinter.fingerprint("SELECT * FROM product WHERE name = 'open")).isEmpty();
    }
}
