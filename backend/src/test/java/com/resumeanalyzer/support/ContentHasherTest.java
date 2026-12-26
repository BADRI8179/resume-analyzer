package com.resumeanalyzer.support;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ContentHasherTest {

    @Test
    void sameContentGivesSameHashIgnoringSurroundingWhitespaceAndNull() {
        assertThat(ContentHasher.sha256Hex("backend", " resume text ", null))
                .isEqualTo(ContentHasher.sha256Hex("backend", "resume text", ""));
    }

    @Test
    void differentPartBoundariesDoNotCollide() {
        assertThat(ContentHasher.sha256Hex("ab", "c")).isNotEqualTo(ContentHasher.sha256Hex("a", "bc"));
    }

    @Test
    void producesA64CharHexDigest() {
        assertThat(ContentHasher.sha256Hex("x")).hasSize(64).matches("[0-9a-f]+");
    }
}
