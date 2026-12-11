package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * PATCH /api/v1/projects/{id} body: partial update.
 * Omitted fields and fields sent as explicit null are left unchanged (null never clears).
 * skillIds, when present, replaces the whole tech stack ([] empties it).
 */
public record PatchProjectRequestDTO(
        @Size(min = 1, max = 200, message = "Title must be between 1 and 200 characters")
        String title,

        @Size(min = 1, max = 255, message = "Description must be between 1 and 255 characters")
        String description,

        @URL(message = "Please enter a valid URL")
        String githubUrl,

        List<Long> skillIds
) {
}
