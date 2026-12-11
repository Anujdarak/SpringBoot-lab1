package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/** Compact developer view used in list and search responses. */
public record DeveloperSummaryDTO(
        Long id,
        String name,
        String email,
        Double yearsOfExperience,
        List<String> skills
) {
}
