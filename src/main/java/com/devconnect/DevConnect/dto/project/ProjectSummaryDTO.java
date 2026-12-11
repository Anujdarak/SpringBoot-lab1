package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperRefDTO;

import java.time.LocalDateTime;
import java.util.List;

/** Compact project view used in list, search and by-developer responses. */
public record ProjectSummaryDTO(
        Long id,
        String title,
        DeveloperRefDTO owner,
        List<String> techStack,
        LocalDateTime createdAt
) {
}
