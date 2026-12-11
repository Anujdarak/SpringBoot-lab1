package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * PUT /api/v1/projects/{id} body: full replacement of every client-editable field.
 * The owner is set at creation and is not part of the update contract.
 * An omitted githubUrl is cleared; skillIds is required ([] clears the stack).
 */
public record ReplaceProjectRequestDTO(
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must not exceed 200 characters")
        String title,

        @NotBlank(message = "Description is required")
        @Size(max = 255, message = "Description must not exceed 255 characters")
        String description,

        @URL(message = "Please enter a valid URL")
        String githubUrl,

        @NotNull(message = "skillIds is required for a full update (use [] for an empty tech stack)")
        List<Long> skillIds
) {
}
