package com.resumeanalyzer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BulletRewriteRequest {

    @NotBlank(message = "Bullet text is required")
    @Size(min = 5, max = 500, message = "Bullet must be between 5 and 500 characters")
    private String bullet;

    @NotBlank(message = "Target role is required")
    @Size(max = 100, message = "Target role must be under 100 characters")
    private String targetRole;
}
