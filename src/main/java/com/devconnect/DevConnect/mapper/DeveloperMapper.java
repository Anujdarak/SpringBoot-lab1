package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.model.Developer;

/**
 * Entity <-> DTO conversion for developers. Used only by the service layer.
 * Relationship fields (skills) are resolved by the service and passed in separately.
 */
public final class DeveloperMapper {

    private DeveloperMapper() {}

    public static Developer toNewEntity(CreateDeveloperRequestDTO dto) {
        Developer developer = new Developer();
        developer.setName(dto.name());
        developer.setEmail(dto.email());
        developer.setPhoneNumber(dto.phoneNumber());
        developer.setBio(dto.bio());
        developer.setGitHubURL(dto.githubUrl());
        developer.setLinkedInURL(dto.linkedInUrl());
        developer.setYearsOfExperience(dto.yearsOfExperience());
        return developer;
    }

    /** Full update: every editable field is overwritten (null clears optional fields). */
    public static void replace(Developer developer, ReplaceDeveloperRequestDTO dto) {
        developer.setName(dto.name());
        developer.setEmail(dto.email());
        developer.setPhoneNumber(dto.phoneNumber());
        developer.setBio(dto.bio());
        developer.setGitHubURL(dto.githubUrl());
        developer.setLinkedInURL(dto.linkedInUrl());
        developer.setYearsOfExperience(dto.yearsOfExperience());
    }

    /** Partial update: only non-null fields are applied. */
    public static void patch(Developer developer, PatchDeveloperRequestDTO dto) {
        if (dto.name() != null) developer.setName(dto.name());
        if (dto.email() != null) developer.setEmail(dto.email());
        if (dto.phoneNumber() != null) developer.setPhoneNumber(dto.phoneNumber());
        if (dto.bio() != null) developer.setBio(dto.bio());
        if (dto.githubUrl() != null) developer.setGitHubURL(dto.githubUrl());
        if (dto.linkedInUrl() != null) developer.setLinkedInURL(dto.linkedInUrl());
        if (dto.yearsOfExperience() != null) developer.setYearsOfExperience(dto.yearsOfExperience());
    }

    public static DeveloperResponseDTO toResponse(Developer d) {
        return new DeveloperResponseDTO(
                d.getDeveloperId(),
                d.getName(),
                d.getEmail(),
                d.getPhoneNumber(),
                d.getBio(),
                d.getYearsOfExperience(),
                d.getGitHubURL(),
                d.getLinkedInURL(),
                SkillMapper.toSummaries(d.getSkills()),
                d.getActiveProjectCount(),
                d.getCreatedAt(),
                d.getUpdatedAt()
        );
    }

    public static DeveloperSummaryDTO toSummary(Developer d) {
        return new DeveloperSummaryDTO(
                d.getDeveloperId(),
                d.getName(),
                d.getEmail(),
                d.getYearsOfExperience(),
                SkillMapper.toNames(d.getSkills())
        );
    }

    public static DeveloperRefDTO toRef(Developer d) {
        return d == null ? null : new DeveloperRefDTO(d.getDeveloperId(), d.getName());
    }
}
