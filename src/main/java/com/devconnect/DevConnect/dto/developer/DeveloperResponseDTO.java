package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;

import java.time.LocalDateTime;
import java.util.List;

/** Single-developer response (create, get by id, PUT, PATCH). */
public record DeveloperResponseDTO(
        Long id,
        String name,
        String email,
        String phoneNumber,
        String bio,
        Double yearsOfExperience,
        String githubUrl,
        String linkedInUrl,
        List<SkillSummaryDTO> skills,
        int activeProjectCount,      // computed: number of projects this developer owns
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
