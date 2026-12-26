package com.resumeanalyzer.analysis;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AtsCheckerTest {

    private static final String STRONG = """
            Jane Doe
            jane@example.com | +91 98765 43210 | github.com/jane | linkedin.com/in/jane

            Summary
            Backend developer.

            Skills
            Java, Spring Boot, MySQL, Docker

            Projects
            Built a service desk used by 200+ users. Reduced triage time by 40%. Deployed on Render.
            Automated alerts, designed the schema, implemented JWT auth, integrated an AI API.

            Education
            B.Tech

            Experience
            Intern
            Developed APIs, optimized queries by 30%, migrated 5k records.
            """;

    @Test
    void strongResumeScoresHighAndFindsContactAndSections() {
        AtsReport report = AtsChecker.check(STRONG);
        assertThat(report.score()).isGreaterThanOrEqualTo(80);
        assertThat(report.checks()).filteredOn(c -> c.label().equals("Contact details"))
                .allMatch(c -> c.status() == AtsReport.Status.PASS);
        assertThat(report.metricCount()).isGreaterThanOrEqualTo(3);
    }

    @Test
    void weakResumeIsFlaggedAndScoresLow() {
        AtsReport report = AtsChecker.check("I am a hard working team player responsible for many things. Worked on stuff etc.");
        assertThat(report.score()).isLessThan(20);
        assertThat(report.weakPhrases()).contains("hard working", "team player", "responsible for", "worked on");
    }

    @Test
    void sameInputAlwaysGivesSameScore() {
        assertThat(AtsChecker.check(STRONG).score()).isEqualTo(AtsChecker.check(STRONG).score());
    }

    @Test
    void nullTextDoesNotThrow() {
        assertThat(AtsChecker.check(null).score()).isZero();
    }
}
