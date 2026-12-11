package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * POST /api/v1/projects body.
 * The owner and tech stack are referenced by ID and resolved through repositories.
 * id and createdAt are server-controlled. skillIds is optional (default: empty stack).
 */
public record CreateProjectRequestDTO(
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must not exceed 200 characters")
        String title,

        @NotBlank(message = "Description is required")
        @Size(max = 255, message = "Description must not exceed 255 characters")
        String description,

        @URL(message = "Please enter a valid URL")
        String githubUrl,

        @NotNull(message = "ownerId is required")
        Long ownerId,

        List<Long> skillIds
) {
}
