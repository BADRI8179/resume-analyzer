package com.resumeanalyzer.service;

import com.resumeanalyzer.entity.RoleKeyword;
import com.resumeanalyzer.repository.RoleKeywordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Computes an objective, explainable keyword-match score, independent of the
 * AI's qualitative judgement. This gives the user two complementary signals:
 * the AI's subjective analysis, and a deterministic percentage they can trust
 * and reproduce.
 */
@Service
@RequiredArgsConstructor
public class KeywordMatchService {

    private final RoleKeywordRepository roleKeywordRepository;

    public record KeywordMatchResult(double percentage, List<String> matched, List<String> missing, String matchedRoleBank) {}

    public KeywordMatchResult match(String targetRole, String resumeText) {
        String normalizedRole = targetRole.trim();
        List<RoleKeyword> roleKeywords = roleKeywordRepository.findByRoleIgnoreCase(normalizedRole);
        String bankRoleUsed = roleKeywords.isEmpty() ? null : normalizedRole;

        if (roleKeywords.isEmpty()) {
            // No exact match - the target role field is free text, so "Backend Engineer",
            // "Senior Backend Developer", etc. won't exact-match a seeded "Backend Developer"
            // bank even though it's clearly the closest fit. Try to find the closest seeded
            // role before giving up entirely.
            String bestMatch = findClosestSeededRole(normalizedRole);
            if (bestMatch != null) {
                roleKeywords = roleKeywordRepository.findByRoleIgnoreCase(bestMatch);
                bankRoleUsed = bestMatch;
            }
        }

        if (roleKeywords.isEmpty()) {
            // Genuinely no curated keyword bank fits this role - fall back gracefully.
            return new KeywordMatchResult(0.0, List.of(), List.of(), null);
        }

        String normalizedResume = resumeText.toLowerCase();

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();

        for (RoleKeyword rk : roleKeywords) {
            String keyword = rk.getKeyword().toLowerCase();
            // Word-boundary match so "java" doesn't match inside "javascript".
            Pattern pattern = Pattern.compile("\\b" + Pattern.quote(keyword) + "\\b");
            if (pattern.matcher(normalizedResume).find()) {
                matched.add(rk.getKeyword());
            } else {
                missing.add(rk.getKeyword());
            }
        }

        double percentage = (matched.size() * 100.0) / roleKeywords.size();
        return new KeywordMatchResult(Math.round(percentage * 100.0) / 100.0, matched, missing, bankRoleUsed);
    }

    /**
     * Finds the seeded role that best overlaps with the user's free-text target role,
     * using word-level overlap (e.g. "Senior Backend Engineer" vs seeded "Backend Developer"
     * share the word "backend"). Returns null if nothing overlaps meaningfully.
     */
    private String findClosestSeededRole(String inputRole) {
        Set<String> inputWords = normalizeToWords(inputRole);
        if (inputWords.isEmpty()) {
            return null;
        }

        String bestRole = null;
        int bestOverlap = 0;

        for (String seededRole : roleKeywordRepository.findDistinctRoles()) {
            Set<String> seededWords = normalizeToWords(seededRole);
            int overlap = (int) seededWords.stream().filter(inputWords::contains).count();

            // A direct substring match either direction counts as strong overlap too,
            // e.g. input "Backend" alone should still match seeded "Backend Developer".
            if (seededRole.toLowerCase().contains(inputRole.toLowerCase())
                    || inputRole.toLowerCase().contains(seededRole.toLowerCase())) {
                overlap += 2;
            }

            if (overlap > bestOverlap) {
                bestOverlap = overlap;
                bestRole = seededRole;
            }
        }

        // Require at least one real signal (a shared word or substring) - otherwise
        // two unrelated roles could coincidentally "match" on nothing meaningful.
        return bestOverlap > 0 ? bestRole : null;
    }

    private Set<String> normalizeToWords(String text) {
        // Drop common filler words ("senior", "junior", "sr", "jr", "i", "ii", "iii")
        // that would otherwise create false overlap between unrelated roles.
        Set<String> stopWords = Set.of("senior", "junior", "sr", "jr", "i", "ii", "iii", "lead", "principal", "the", "a", "and");

        return Arrays.stream(text.toLowerCase().split("[^a-z0-9+#]+"))
                .filter(w -> !w.isBlank() && !stopWords.contains(w))
                .collect(Collectors.toSet());
    }
}
