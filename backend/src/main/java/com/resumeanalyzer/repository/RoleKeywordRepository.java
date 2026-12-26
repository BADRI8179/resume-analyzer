package com.resumeanalyzer.repository;

import com.resumeanalyzer.entity.RoleKeyword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RoleKeywordRepository extends JpaRepository<RoleKeyword, Long> {
    List<RoleKeyword> findByRoleIgnoreCase(String role);

    @Query("SELECT DISTINCT rk.role FROM RoleKeyword rk")
    List<String> findDistinctRoles();

    boolean existsByRoleIgnoreCaseAndKeywordIgnoreCase(String role, String keyword);

    @Query("SELECT rk.role, COUNT(rk) FROM RoleKeyword rk GROUP BY rk.role ORDER BY rk.role")
    List<Object[]> countKeywordsPerRole();
}
