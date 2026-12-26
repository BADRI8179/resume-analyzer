package com.resumeanalyzer.controller;

import com.resumeanalyzer.repository.RoleKeywordRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@Tag(name = "Roles")
public class RoleController {

    private final RoleKeywordRepository roleKeywordRepository;

    @Operation(summary = "All roles that have a keyword bank (used for autocomplete)")
    @GetMapping
    public List<String> roles() {
        return roleKeywordRepository.findDistinctRoles().stream().sorted(String.CASE_INSENSITIVE_ORDER).toList();
    }
}
