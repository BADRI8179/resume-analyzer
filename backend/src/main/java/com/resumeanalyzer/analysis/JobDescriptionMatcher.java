package com.resumeanalyzer.analysis;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Compares a resume to a pasted job description. Pulls the skills/tools the posting
 * actually asks for (known tech terms, plus any other word repeated in the posting)
 * and reports which ones the resume covers. Deterministic and explainable.
 */
public final class JobDescriptionMatcher {

    private JobDescriptionMatcher() {}

    private static final int MAX_TERMS = 30;

    // Multi-word or punctuated skills, checked as phrases before tokenising.
    private static final List<String> PHRASES = List.of(
            "spring boot", "machine learning", "deep learning", "rest api", "restful api", "ci/cd",
            "node.js", "next.js", "react.js", "vue.js", "unit testing", "data structures",
            "system design", "version control", "power bi", "help desk", "service desk",
            "active directory", "incident management", "problem solving", "microservices",
            "project management", "customer support", "data analysis", "cloud computing");

    private static final Set<String> TECH = Set.copyOf(List.of(
            "java", "python", "javascript", "typescript", "c#", "c++", "go", "golang", "rust", "kotlin", "swift", "php", "ruby", "scala", "sql", "nosql",
            "html", "css", "react", "angular", "vue", "redux", "tailwind", "bootstrap", "node", "express", "django", "flask", "fastapi", "spring", "hibernate", "jpa",
            "mysql", "postgresql", "postgres", "mongodb", "redis", "oracle", "kafka", "rabbitmq", "elasticsearch",
            "aws", "azure", "gcp", "docker", "kubernetes", "terraform", "ansible", "jenkins", "git", "github", "gitlab", "linux", "bash", "devops",
            "junit", "selenium", "cypress", "postman", "jira", "agile", "scrum", "kanban",
            "tableau", "excel", "pandas", "numpy", "tensorflow", "pytorch", "spark", "hadoop", "etl", "api", "apis", "rest", "graphql", "json", "oauth", "jwt",
            "itil", "networking", "tcp", "dns", "dhcp", "vpn", "firewall", "windows", "servicenow", "figma", "sap", "salesforce"));

    private static final Set<String> STOP = Set.copyOf(List.of(
            "the", "and", "for", "with", "you", "your", "our", "are", "will", "have", "has", "this", "that", "from", "their", "they", "them", "who", "all", "any",
            "can", "not", "but", "per", "etc", "into", "out", "use", "using", "used", "new", "well", "also", "such", "other", "more", "most", "must", "should",
            "work", "working", "works", "team", "teams", "experience", "experienced", "years", "year", "ability", "able", "strong", "good", "great", "skills", "skill",
            "knowledge", "understanding", "role", "job", "candidate", "company", "responsibilities", "requirements", "preferred", "required", "plus", "including",
            "include", "looking", "join", "help", "build", "develop", "support", "business", "customers", "customer", "software", "engineer", "developer", "position",
            "opportunity", "excellent", "communication", "environment", "across", "within", "between", "while", "about", "what", "when", "where", "which", "one",
            "two", "three", "may", "make", "high", "key", "day", "get", "us", "we", "be", "is", "to", "of", "in", "on", "an", "as", "at", "by", "or", "it", "if",
            "so", "do", "no", "up", "other", "than", "then", "its", "his", "her", "how", "why", "both", "each", "every", "ensure", "provide", "related", "based",
            "degree", "bachelor", "bachelors", "master", "equivalent", "benefits", "salary", "apply", "full", "time", "part", "remote", "hybrid", "onsite"));

    public static JdMatchResult match(String jobDescription, String resumeText) {
        if (jobDescription == null || jobDescription.isBlank()) {
            return new JdMatchResult(0, 0, List.of(), List.of());
        }
        String jd = jobDescription.toLowerCase();
        String resume = (resumeText == null ? "" : resumeText).toLowerCase();

        // term -> frequency (insertion-ordered so ties keep posting order)
        Map<String, Integer> freq = new LinkedHashMap<>();

        for (String phrase : PHRASES) {
            int c = count(jd, phrase);
            if (c > 0) freq.merge(phrase, c, Integer::sum);
        }

        Map<String, Integer> words = new LinkedHashMap<>();
        for (String tok : jd.split("[^a-z0-9+#]+")) {
            if (tok.length() < 2) continue; // bare letters like "c" or "r" are too ambiguous
            if (STOP.contains(tok) || tok.chars().allMatch(Character::isDigit)) continue;
            words.merge(tok, 1, Integer::sum);
        }
        // "spring boot" already covers "spring" and "boot" when they only appear together.
        for (Map.Entry<String, Integer> pe : new ArrayList<>(freq.entrySet())) {
            for (String part : pe.getKey().split("[^a-z0-9+#]+")) {
                Integer wc = words.get(part);
                if (wc != null && wc <= pe.getValue()) words.remove(part);
            }
        }
        for (Map.Entry<String, Integer> e : words.entrySet()) {
            boolean tech = TECH.contains(e.getKey());
            if (tech || e.getValue() >= 2) freq.merge(e.getKey(), e.getValue(), Integer::sum);
        }

        // Highest frequency first, tech terms win ties, capped.
        List<Map.Entry<String, Integer>> ranked = new ArrayList<>(freq.entrySet());
        ranked.sort((a, b) -> {
            int cmp = Integer.compare(b.getValue(), a.getValue());
            if (cmp != 0) return cmp;
            return Boolean.compare(TECH.contains(b.getKey()), TECH.contains(a.getKey()));
        });
        if (ranked.size() > MAX_TERMS) ranked = ranked.subList(0, MAX_TERMS);

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (Map.Entry<String, Integer> e : ranked) {
            if (containsTerm(resume, e.getKey())) matched.add(e.getKey()); else missing.add(e.getKey());
        }

        int total = matched.size() + missing.size();
        double pct = total == 0 ? 0 : Math.round(matched.size() * 10000.0 / total) / 100.0;
        return new JdMatchResult(pct, total, matched, missing);
    }

    private static boolean containsTerm(String haystack, String term) {
        return Pattern.compile("(?<![a-z0-9])" + Pattern.quote(term) + "(?![a-z0-9])").matcher(haystack).find();
    }

    private static int count(String haystack, String term) {
        var m = Pattern.compile("(?<![a-z0-9])" + Pattern.quote(term) + "(?![a-z0-9])").matcher(haystack);
        int n = 0;
        while (m.find()) n++;
        return n;
    }
}
