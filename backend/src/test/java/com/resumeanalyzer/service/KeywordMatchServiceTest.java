package com.resumeanalyzer.service;

import com.resumeanalyzer.entity.RoleKeyword;
import com.resumeanalyzer.repository.RoleKeywordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KeywordMatchServiceTest {

    @Mock
    private RoleKeywordRepository roleKeywordRepository;

    @InjectMocks
    private KeywordMatchService keywordMatchService;

    private final List<RoleKeyword> backendDeveloperKeywords = List.of(
            RoleKeyword.builder().role("Backend Developer").keyword("java").build(),
            RoleKeyword.builder().role("Backend Developer").keyword("spring boot").build(),
            RoleKeyword.builder().role("Backend Developer").keyword("docker").build(),
            RoleKeyword.builder().role("Backend Developer").keyword("kubernetes").build()
    );

    @BeforeEach
    void setUp() {
        when(roleKeywordRepository.findDistinctRoles()).thenReturn(List.of("Backend Developer", "Frontend Developer"));
    }

    @Test
    void exactRoleMatch_computesCorrectPercentageAndSplitsMatchedAndMissing() {
        when(roleKeywordRepository.findByRoleIgnoreCase("Backend Developer")).thenReturn(backendDeveloperKeywords);

        String resume = "Experienced with Java and Spring Boot, containerized services with Docker.";
        KeywordMatchService.KeywordMatchResult result = keywordMatchService.match("Backend Developer", resume);

        // 3 of 4 keywords present (java, spring boot, docker) - kubernetes missing
        assertThat(result.percentage()).isEqualTo(75.0);
        assertThat(result.matched()).containsExactlyInAnyOrder("java", "spring boot", "docker");
        assertThat(result.missing()).containsExactly("kubernetes");
        assertThat(result.matchedRoleBank()).isEqualTo("Backend Developer");
    }

    @Test
    void wordBoundaryMatching_javaDoesNotFalsePositiveOnJavascript() {
        when(roleKeywordRepository.findByRoleIgnoreCase("Backend Developer")).thenReturn(backendDeveloperKeywords);

        // Resume mentions "javascript" but never bare "java" - the word-boundary
        // regex must not treat "java" as a substring match inside "javascript".
        String resume = "Frontend work in javascript, some spring boot experience.";
        KeywordMatchService.KeywordMatchResult result = keywordMatchService.match("Backend Developer", resume);

        assertThat(result.matched()).doesNotContain("java");
        assertThat(result.matched()).contains("spring boot");
    }

    @Test
    void noExactMatch_fallsBackToClosestSeededRoleByWordOverlap() {
        when(roleKeywordRepository.findByRoleIgnoreCase("Senior Backend Developer")).thenReturn(List.of());
        when(roleKeywordRepository.findByRoleIgnoreCase("Backend Developer")).thenReturn(backendDeveloperKeywords);

        String resume = "Experienced with Java and Spring Boot.";
        KeywordMatchService.KeywordMatchResult result = keywordMatchService.match("Senior Backend Developer", resume);

        // "Senior" is a filler word stripped before comparison; "Backend Developer"
        // should be picked via the shared "backend"/"developer" word overlap.
        assertThat(result.matchedRoleBank()).isEqualTo("Backend Developer");
        assertThat(result.matched()).contains("java", "spring boot");
    }

    @Test
    void noSeededRoleFitsAtAll_returnsZeroWithEmptyListsAndNullBank() {
        when(roleKeywordRepository.findByRoleIgnoreCase(anyString())).thenReturn(List.of());

        KeywordMatchService.KeywordMatchResult result =
                keywordMatchService.match("Astrophysicist", "Some completely unrelated resume text.");

        assertThat(result.percentage()).isZero();
        assertThat(result.matched()).isEmpty();
        assertThat(result.missing()).isEmpty();
        assertThat(result.matchedRoleBank()).isNull();
    }
}
