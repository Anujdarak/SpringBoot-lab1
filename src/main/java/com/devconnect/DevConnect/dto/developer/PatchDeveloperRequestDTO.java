package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * PATCH /api/v1/developers/{id} body: a partial update.
 * A field that is omitted OR sent as explicit null is left unchanged; null never
 * clears a value. To clear an optional field (githubUrl, linkedInUrl), use PUT.
 * skillIds, when present, replaces the whole skill set ([] removes all skills).
 */
public record PatchDeveloperRequestDTO(
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @Email(message = "Email must be a valid email address.")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        String email,

        @Pattern(
                regexp = "^\\+[1-9]\\d{6,14}$",
                message = "Phone number must be in valid E.164 international format (e.g., +919876543210)"
        )
        String phoneNumber,

        @Size(min = 1, max = 2000, message = "Bio must be between 1 and 2000 characters")
        String bio,

        @URL(message = "Please enter a valid URL")
        String githubUrl,

        @URL(message = "Please enter a valid URL")
        String linkedInUrl,

        @Min(value = 0, message = "Years of experience cannot be negative")
        @Max(value = 60, message = "Years of experience cannot exceed 60")
        Double yearsOfExperience,

        List<Long> skillIds
) {
}
