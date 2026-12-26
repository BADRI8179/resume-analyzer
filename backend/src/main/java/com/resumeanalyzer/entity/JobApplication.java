package com.resumeanalyzer.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** One job the user is tracking: where it is in the pipeline, plus an optional linked resume scan. */
@Entity
@Table(name = "job_applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 100)
    private String company;

    @Column(nullable = false, length = 150)
    private String jobTitle;

    /** SAVED, APPLIED, INTERVIEW, OFFER or REJECTED. */
    @Column(nullable = false, length = 20)
    private String status;

    @Column(length = 500)
    private String jobUrl;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String notes;

    /** Optional link to one of the same user's analyses (checked in the service). */
    @Column
    private Long analysisId;

    @Column
    private LocalDate appliedDate;

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Builder.Default
    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    void touch() {
        this.updatedAt = LocalDateTime.now();
    }
}
