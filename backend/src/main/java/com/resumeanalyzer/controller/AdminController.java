package com.resumeanalyzer.controller;

import com.resumeanalyzer.dto.AdminDtos.AdminStats;
import com.resumeanalyzer.dto.AdminDtos.KeywordItem;
import com.resumeanalyzer.dto.AdminDtos.KeywordRequest;
import com.resumeanalyzer.dto.AdminDtos.RoleSummary;
import com.resumeanalyzer.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Admin-only endpoints. Access is enforced in SecurityConfig: /api/admin/** requires ROLE_ADMIN. */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Usage stats and keyword-bank management (ADMIN role only)")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    private final AdminService adminService;

    @Operation(summary = "Usage statistics")
    @GetMapping("/stats")
    public AdminStats stats() {
        return adminService.stats();
    }

    @Operation(summary = "List roles with keyword counts")
    @GetMapping("/roles")
    public List<RoleSummary> roles() {
        return adminService.roles();
    }

    @Operation(summary = "List keywords for a role")
    @GetMapping("/keywords")
    public List<KeywordItem> keywords(@RequestParam String role) {
        return adminService.keywords(role);
    }

    @Operation(summary = "Add a keyword to a role (creates the role if new)")
    @PostMapping("/keywords")
    public ResponseEntity<KeywordItem> addKeyword(@Valid @RequestBody KeywordRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.addKeyword(request));
    }

    @Operation(summary = "Delete a keyword")
    @DeleteMapping("/keywords/{id}")
    public ResponseEntity<Void> deleteKeyword(@PathVariable Long id) {
        adminService.deleteKeyword(id);
        return ResponseEntity.noContent().build();
    }
}
