package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.model.Project;

/**
 * Entity <-> DTO conversion for projects. Used only by the service layer.
 * Owner and tech stack are resolved from IDs by the service and assigned there.
 */
public final class ProjectMapper {

    private ProjectMapper() {}

    public static Project toNewEntity(CreateProjectRequestDTO dto) {
        Project project = new Project();
        project.setProjectTitle(dto.title());
        project.setDescription(dto.description());
        project.setGithubUrl(dto.githubUrl());
        return project;
    }

    public static void replace(Project project, ReplaceProjectRequestDTO dto) {
        project.setProjectTitle(dto.title());
        project.setDescription(dto.description());
        project.setGithubUrl(dto.githubUrl());
    }

    public static void patch(Project project, PatchProjectRequestDTO dto) {
        if (dto.title() != null) project.setProjectTitle(dto.title());
        if (dto.description() != null) project.setDescription(dto.description());
        if (dto.githubUrl() != null) project.setGithubUrl(dto.githubUrl());
    }

    public static ProjectResponseDTO toResponse(Project p) {
        return new ProjectResponseDTO(
                p.getProjectId(),
                p.getProjectTitle(),
                p.getDescription(),
                p.getGithubUrl(),
                DeveloperMapper.toRef(p.getOwner()),
                SkillMapper.toSummaries(p.getTechStack()),
                p.getMembers() == null ? 0 : p.getMembers().size(),
                p.getCreatedAt()
        );
    }

    public static ProjectSummaryDTO toSummary(Project p) {
        return new ProjectSummaryDTO(
                p.getProjectId(),
                p.getProjectTitle(),
                DeveloperMapper.toRef(p.getOwner()),
                SkillMapper.toNames(p.getTechStack()),
                p.getCreatedAt()
        );
    }
}
