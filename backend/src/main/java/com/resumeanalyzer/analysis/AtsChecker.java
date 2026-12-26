package com.resumeanalyzer.analysis;

import com.resumeanalyzer.analysis.AtsReport.Check;
import com.resumeanalyzer.analysis.AtsReport.Status;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Deterministic ATS-readiness checks computed purely from resume text. No AI, no
 * database: the same text always yields the same score, and every point can be
 * explained to the user.
 */
public final class AtsChecker {

    private AtsChecker() {}

    private static final Pattern EMAIL = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    private static final Pattern PHONE = Pattern.compile("(\\+?\\d[\\d\\s().-]{8,}\\d)");
    private static final Pattern LINKS = Pattern.compile("(linkedin\\.com|github\\.com|gitlab\\.com|portfolio|behance\\.net)", Pattern.CASE_INSENSITIVE);
    private static final Pattern METRIC = Pattern.compile(
            "(\\d+\\s?%|[$₹€£]\\s?\\d|\\b\\d+(?:\\.\\d+)?\\s?[kKmMxX]\\b|\\b\\d{2,}\\+?\\s+(?:users|customers|requests|records|clients|tickets|endpoints|apis|services|projects|students|members|engineers|developers))");

    private static final List<String> WEAK_PHRASES = List.of(
            "responsible for", "worked on", "helped with", "duties included", "tasked with",
            "team player", "hard working", "hard-working", "go-getter", "detail oriented",
            "detail-oriented", "results-driven", "results driven", "references available", "etc.");

    private static final Set<String> ACTION_VERBS = Set.of(
            "built", "developed", "designed", "implemented", "created", "led", "managed", "improved",
            "reduced", "increased", "optimized", "optimised", "automated", "deployed", "launched",
            "architected", "migrated", "integrated", "delivered", "resolved", "analyzed", "analysed",
            "engineered", "configured", "maintained", "mentored", "streamlined", "refactored",
            "tested", "secured", "monitored", "collaborated", "established", "drove", "owned",
            "troubleshot", "diagnosed", "documented", "trained", "coordinated", "supported");

    private static final List<SectionSpec> SECTIONS = List.of(
            new SectionSpec("Summary / Objective", "summary|objective|profile|about me"),
            new SectionSpec("Experience", "experience|employment|work history|internship|internships"),
            new SectionSpec("Education", "education|academic|qualification|qualifications"),
            new SectionSpec("Skills", "skills|technical skills|technologies|tech stack|core competencies"),
            new SectionSpec("Projects", "projects|personal projects|academic projects"));

    private record SectionSpec(String label, String alternation) {}

    public static AtsReport check(String resumeText) {
        String text = resumeText == null ? "" : resumeText;
        String lower = text.toLowerCase();
        List<Check> checks = new ArrayList<>();
        double earned = 0;
        double possible = 0;

        // 1. Contact details (weight 15)
        boolean email = EMAIL.matcher(text).find();
        boolean phone = PHONE.matcher(text).find();
        boolean links = LINKS.matcher(text).find();
        int contactHits = (email ? 1 : 0) + (phone ? 1 : 0);
        Status contact = contactHits == 2 ? Status.PASS : contactHits == 1 ? Status.WARN : Status.FAIL;
        List<String> contactMissing = new ArrayList<>();
        if (!email) contactMissing.add("email");
        if (!phone) contactMissing.add("phone number");
        checks.add(new Check("Contact details", contact,
                contact == Status.PASS ? "Email and phone found."
                        : "Missing: " + String.join(", ", contactMissing) + ". Recruiters and ATS parsers look for both."));
        earned += points(contact, 15);
        possible += 15;

        // 2. Professional links (weight 5)
        Status linkStatus = links ? Status.PASS : Status.WARN;
        checks.add(new Check("LinkedIn / GitHub / portfolio link", linkStatus,
                links ? "Profile link found." : "No LinkedIn, GitHub or portfolio link found. Add at least one."));
        earned += points(linkStatus, 5);
        possible += 5;

        // 3. Standard sections (weight 25, split across the sections)
        List<String> missingSections = new ArrayList<>();
        int found = 0;
        for (SectionSpec s : SECTIONS) {
            if (hasHeading(text, s.alternation())) found++; else missingSections.add(s.label());
        }
        Status sectionStatus = found >= 4 ? Status.PASS : found >= 3 ? Status.WARN : Status.FAIL;
        checks.add(new Check("Standard sections", sectionStatus,
                missingSections.isEmpty() ? "All five standard sections detected."
                        : "Not detected: " + String.join(", ", missingSections) + ". ATS software sorts content by these headings."));
        earned += 25.0 * found / SECTIONS.size();
        possible += 25;

        // 4. Action verbs (weight 15)
        Set<String> verbs = new LinkedHashSet<>();
        Matcher w = Pattern.compile("[a-z]+").matcher(lower);
        while (w.find()) {
            if (ACTION_VERBS.contains(w.group())) verbs.add(w.group());
        }
        Status verbStatus = verbs.size() >= 6 ? Status.PASS : verbs.size() >= 3 ? Status.WARN : Status.FAIL;
        checks.add(new Check("Strong action verbs", verbStatus,
                verbs.size() + " distinct action verbs found" + (verbStatus == Status.PASS ? "." : ". Start bullets with verbs like built, automated, reduced, deployed.")));
        earned += points(verbStatus, 15);
        possible += 15;

        // 5. Quantified impact (weight 20)
        int metrics = 0;
        Matcher m = METRIC.matcher(text);
        while (m.find()) metrics++;
        Status metricStatus = metrics >= 4 ? Status.PASS : metrics >= 2 ? Status.WARN : Status.FAIL;
        checks.add(new Check("Quantified achievements", metricStatus,
                metrics + " measurable result" + (metrics == 1 ? "" : "s") + " found"
                        + (metricStatus == Status.PASS ? "." : ". Add numbers: % faster, users served, tickets closed, cost saved.")));
        earned += points(metricStatus, 20);
        possible += 20;

        // 6. Weak / cliche phrases (weight 10)
        List<String> weak = new ArrayList<>();
        for (String p : WEAK_PHRASES) {
            if (lower.contains(p)) weak.add(p);
        }
        Status weakStatus = weak.isEmpty() ? Status.PASS : weak.size() <= 2 ? Status.WARN : Status.FAIL;
        checks.add(new Check("Weak or cliche phrases", weakStatus,
                weak.isEmpty() ? "None found." : "Found: " + String.join(", ", weak) + ". Replace with specific outcomes."));
        earned += points(weakStatus, 10);
        possible += 10;

        // 7. Length (weight 10)
        int words = text.isBlank() ? 0 : text.trim().split("\\s+").length;
        Status lengthStatus = (words >= 250 && words <= 900) ? Status.PASS : (words >= 150 && words <= 1200) ? Status.WARN : Status.FAIL;
        String lengthDetail = words < 250 ? words + " words - on the short side; aim for 300-700."
                : words > 900 ? words + " words - too long; trim to one or two pages."
                : words + " words - a good length.";
        checks.add(new Check("Length", lengthStatus, lengthDetail));
        earned += points(lengthStatus, 10);
        possible += 10;

        int score = (int) Math.round(earned * 100.0 / possible);
        return new AtsReport(score, words, metrics, checks, weak, new ArrayList<>(verbs));
    }

    private static double points(Status status, double weight) {
        return switch (status) {
            case PASS -> weight;
            case WARN -> weight / 2;
            case FAIL -> 0;
        };
    }

    /** A heading is a short line that is essentially just the section name. */
    private static boolean hasHeading(String text, String alternation) {
        Pattern p = Pattern.compile("^\\W*(?:" + alternation + ")\\W*$", Pattern.CASE_INSENSITIVE);
        for (String line : text.split("\\R")) {
            String t = line.trim();
            if (!t.isEmpty() && t.length() <= 40 && p.matcher(t).matches()) return true;
        }
        return false;
    }
}
