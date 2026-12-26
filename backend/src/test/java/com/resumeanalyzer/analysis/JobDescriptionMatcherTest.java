package com.resumeanalyzer.analysis;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JobDescriptionMatcherTest {

    private static final String JD = "We need a Java developer with Spring Boot, Kubernetes and AWS. "
            + "Experience with REST API design, Docker and CI/CD pipelines. Java and Docker are essential.";

    @Test
    void splitsMatchedAndMissingTerms() {
        JdMatchResult r = JobDescriptionMatcher.match(JD, "Built REST APIs in Java with Spring Boot and Docker.");
        assertThat(r.matched()).contains("java", "docker", "spring boot");
        assertThat(r.missing()).contains("kubernetes", "aws", "ci/cd");
        assertThat(r.percentage()).isBetween(1.0, 99.0);
    }

    @Test
    void javaDoesNotMatchInsideJavascript() {
        JdMatchResult r = JobDescriptionMatcher.match("Java required. Java experience.", "I write JavaScript daily.");
        assertThat(r.matched()).doesNotContain("java");
        assertThat(r.missing()).contains("java");
    }

    @Test
    void blankJobDescriptionYieldsEmptyResult() {
        JdMatchResult r = JobDescriptionMatcher.match("   ", "anything");
        assertThat(r.totalTerms()).isZero();
        assertThat(r.percentage()).isZero();
    }
}
