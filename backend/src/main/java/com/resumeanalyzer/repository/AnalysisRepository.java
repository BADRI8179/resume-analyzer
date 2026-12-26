package com.resumeanalyzer.repository;

import com.resumeanalyzer.entity.Analysis;
import com.resumeanalyzer.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AnalysisRepository extends JpaRepository<Analysis, Long> {
    List<Analysis> findByUserOrderByCreatedAtDesc(User user);

    Optional<Analysis> findByIdAndUser(Long id, User user);

    /** Most recent scan by this user with identical role + resume + job description. */
    Optional<Analysis> findFirstByUserAndContentHashOrderByCreatedAtDesc(User user, String contentHash);

    long countByCreatedAtAfter(LocalDateTime since);

    List<Analysis> findTop300ByOrderByCreatedAtDesc();

    @Query("SELECT AVG(a.overallScore) FROM Analysis a")
    Double averageOverallScore();

    @Query("SELECT a.targetRole, COUNT(a) FROM Analysis a GROUP BY a.targetRole ORDER BY COUNT(a) DESC")
    List<Object[]> countByRole();
}
