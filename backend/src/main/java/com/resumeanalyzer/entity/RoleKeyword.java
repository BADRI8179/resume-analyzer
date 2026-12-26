package com.resumeanalyzer.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "role_keywords")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleKeyword {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String role; // e.g. "Backend Developer", stored lowercase for matching

    @Column(nullable = false)
    private String keyword; // stored lowercase
}
