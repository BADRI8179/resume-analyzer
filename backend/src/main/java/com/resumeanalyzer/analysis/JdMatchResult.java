package com.resumeanalyzer.analysis;

import java.util.List;

/** Result of comparing a resume against a pasted job description. */
public record JdMatchResult(
        double percentage,
        int totalTerms,
        List<String> matched,
        List<String> missing
) {}
