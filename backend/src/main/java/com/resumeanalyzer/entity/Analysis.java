package com.resumeanalyzer.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "analyses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Analysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String targetRole;

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String resumeText;

    @Column(nullable = false)
    private Integer overallScore;

    @Column(length = 64)
    private String contentHash; // SHA-256 of role + resume + job description, for duplicate-scan reuse

    @Column
    private String keywordBankRole; // which seeded role's bank was used (may differ from targetRole if fuzzy-matched)

    @Column(nullable = false)
    private Double keywordMatchPercentage;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String jobDescription; // optional, nullable

    @Lob
    @Column(columnDefinition = "TEXT")
    private String strengths; // stored as JSON array string

    @Lob
    @Column(columnDefinition = "TEXT")
    private String weaknesses; // stored as JSON array string

    @Lob
    @Column(columnDefinition = "TEXT")
    private String suggestions; // stored as JSON array string

    @Lob
    @Column(columnDefinition = "TEXT")
    private String matchedKeywords;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String missingKeywords;

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
