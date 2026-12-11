package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperRefDTO;
import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;

import java.time.LocalDateTime;
import java.util.List;

/** Single-project response (create, get by id, PUT, PATCH). */
public record ProjectResponseDTO(
        Long id,
        String title,
        String description,
        String githubUrl,
        DeveloperRefDTO owner,
        List<SkillSummaryDTO> techStack,
        int memberCount,
        LocalDateTime createdAt
) {
}
