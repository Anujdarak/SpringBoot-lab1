package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.*;

import java.util.List;

public interface ProjectService {

    ProjectResponseDTO createProject(CreateProjectRequestDTO request);

    List<ProjectSummaryDTO> getAllProjects();

    ProjectResponseDTO getProjectById(Long id);

    ProjectResponseDTO replaceProject(Long id, ReplaceProjectRequestDTO request);

    ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request);

    List<ProjectSummaryDTO> getProjectsBySkill(String skill);

    List<ProjectSummaryDTO> getProjectsByDeveloperId(Long developerId);
}
