package io.github.kunalrathod20.nplusone.domain.diagnostic;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DiagnosticCodeTest {

    @Test
    void exposesCandidateCodeForNPlusOneFindings() {
        assertThat(DiagnosticCode.values()).containsExactly(DiagnosticCode.NPLUSONE_CANDIDATE);
    }
}
