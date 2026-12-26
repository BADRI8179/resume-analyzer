package com.resumeanalyzer.analysis;

import java.util.List;

/** Result of the deterministic ATS (applicant tracking system) health check. */
public record AtsReport(
        int score,
        int wordCount,
        int metricCount,
        List<Check> checks,
        List<String> weakPhrases,
        List<String> actionVerbs
) {
    public enum Status { PASS, WARN, FAIL }

    public record Check(String label, Status status, String detail) {}
}
