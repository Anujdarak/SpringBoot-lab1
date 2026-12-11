package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * PUT /api/v1/developers/{id} body: a full replacement of every client-editable field.
 * Optional fields (githubUrl, linkedInUrl) that are omitted are cleared to null.
 * Unlike create, skillIds is required: a full replacement must state the complete
 * skill set ([] clears it).
 */
public record ReplaceDeveloperRequestDTO(
        @NotBlank(message = "Name is required and must not be blank")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Email is required and must not be blank")
        @Email(message = "Email must be a valid email address.")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        String email,

        @NotBlank(message = "Phone is required and must not be blank")
        @Pattern(
                regexp = "^\\+[1-9]\\d{6,14}$",
                message = "Phone number must be in valid E.164 international format (e.g., +919876543210)"
        )
        String phoneNumber,

        @NotBlank(message = "Bio is required and must not be empty")
        @Size(max = 2000, message = "Bio must not exceed 2000 characters")
        String bio,

        @URL(message = "Please enter a valid URL")
        String githubUrl,

        @URL(message = "Please enter a valid URL")
        String linkedInUrl,

        @NotNull(message = "Years of experience is required")
        @Min(value = 0, message = "Years of experience cannot be negative")
        @Max(value = 60, message = "Years of experience cannot exceed 60")
        Double yearsOfExperience,

        @NotNull(message = "skillIds is required for a full update (use [] for no skills)")
        List<Long> skillIds
) {
}
