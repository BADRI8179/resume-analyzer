package com.resumeanalyzer.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeanalyzer.dto.AdminDtos.AdminStats;
import com.resumeanalyzer.dto.AdminDtos.CountItem;
import com.resumeanalyzer.dto.AdminDtos.KeywordItem;
import com.resumeanalyzer.dto.AdminDtos.KeywordRequest;
import com.resumeanalyzer.dto.AdminDtos.RoleSummary;
import com.resumeanalyzer.entity.Analysis;
import com.resumeanalyzer.entity.RoleKeyword;
import com.resumeanalyzer.exception.ApiException;
import com.resumeanalyzer.repository.AnalysisRepository;
import com.resumeanalyzer.repository.RoleKeywordRepository;
import com.resumeanalyzer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserRepository userRepository;
    private final AnalysisRepository analysisRepository;
    private final RoleKeywordRepository roleKeywordRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AdminStats stats() {
        Double avg = analysisRepository.averageOverallScore();

        List<CountItem> topRoles = analysisRepository.countByRole().stream()
                .limit(6)
                .map(row -> new CountItem(String.valueOf(row[0]), ((Number) row[1]).longValue()))
                .toList();

        // Most common missing keywords (top 6) across the 300 most recent scans.
        Map<String, Long> missing = new HashMap<>();
        for (Analysis a : analysisRepository.findTop300ByOrderByCreatedAtDesc()) {
            if (a.getMissingKeywords() == null || a.getMissingKeywords().isBlank()) continue;
            try {
                List<String> words = objectMapper.readValue(a.getMissingKeywords(),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
                for (String w : words) missing.merge(w, 1L, Long::sum);
            } catch (Exception e) {
                log.warn("Skipping unreadable missingKeywords on analysis {}", a.getId());
            }
        }
        List<CountItem> topMissing = missing.entrySet().stream()
                .sorted((x, y) -> Long.compare(y.getValue(), x.getValue()))
                .limit(6)
                .map(e -> new CountItem(e.getKey(), e.getValue()))
                .toList();

        return new AdminStats(
                userRepository.count(),
                analysisRepository.count(),
                avg == null ? 0 : Math.round(avg * 10.0) / 10.0,
                analysisRepository.countByCreatedAtAfter(LocalDateTime.now().minusDays(7)),
                topRoles,
                topMissing);
    }

    public List<RoleSummary> roles() {
        return roleKeywordRepository.countKeywordsPerRole().stream()
                .map(row -> new RoleSummary(String.valueOf(row[0]), ((Number) row[1]).longValue()))
                .toList();
    }

    public List<KeywordItem> keywords(String role) {
        return roleKeywordRepository.findByRoleIgnoreCase(role.trim()).stream()
                .map(rk -> new KeywordItem(rk.getId(), rk.getKeyword()))
                .toList();
    }

    public KeywordItem addKeyword(KeywordRequest request) {
        String keyword = request.keyword().trim().toLowerCase();
        String role = request.role().trim();
        if (roleKeywordRepository.existsByRoleIgnoreCaseAndKeywordIgnoreCase(role, keyword)) {
            throw new ApiException("'" + keyword + "' is already in the " + role + " keyword bank", HttpStatus.CONFLICT);
        }
        // Reuse the existing role's spelling so "backend developer" lands in "Backend Developer".
        String storedRole = roleKeywordRepository.findDistinctRoles().stream()
                .filter(r -> r.equalsIgnoreCase(role)).findFirst().orElse(role);
        RoleKeyword saved = roleKeywordRepository.save(RoleKeyword.builder().role(storedRole).keyword(keyword).build());
        return new KeywordItem(saved.getId(), saved.getKeyword());
    }

    public void deleteKeyword(Long id) {
        if (!roleKeywordRepository.existsById(id)) {
            throw new ApiException("Keyword not found", HttpStatus.NOT_FOUND);
        }
        roleKeywordRepository.deleteById(id);
    }
}
