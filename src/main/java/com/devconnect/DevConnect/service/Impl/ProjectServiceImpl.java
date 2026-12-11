package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        Developer owner = developerRepository.findById(request.ownerId())
                .orElseThrow(() -> new ResourceNotFoundException("Owner developer not found with id " + request.ownerId()));

        if (projectRepository.existsByOwner_DeveloperIdAndProjectTitleIgnoreCase(owner.getDeveloperId(), request.title())) {
            throw new DuplicateResourceException("This owner already has a project titled '" + request.title() + "'");
        }

        Project project = ProjectMapper.toNewEntity(request);
        project.setOwner(owner);
        project.setTechStack(skillResolver.resolve(request.skillIds()));

        return ProjectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryDTO> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(ProjectMapper::toSummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        return ProjectMapper.toResponse(findProject(id));
    }

    @Override
    public ProjectResponseDTO replaceProject(Long id, ReplaceProjectRequestDTO request) {
        Project project = findProject(id);
        ensureUniqueTitle(project, request.title());

        ProjectMapper.replace(project, request);
        project.setTechStack(skillResolver.resolve(request.skillIds()));

        return ProjectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Project project = findProject(id);
        if (request.title() != null) {
            ensureUniqueTitle(project, request.title());
        }

        ProjectMapper.patch(project, request);
        if (request.skillIds() != null) {
            project.setTechStack(skillResolver.resolve(request.skillIds()));
        }

        return ProjectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryDTO> getProjectsBySkill(String skill) {
        return projectRepository.findByTechStackSkillName(skill.trim()).stream()
                .map(ProjectMapper::toSummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id " + developerId);
        }
        return projectRepository.findAllByDeveloperId(developerId).stream()
                .map(ProjectMapper::toSummary)
                .toList();
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id " + id));
    }

    /** Titles are unique per owner (case-insensitive). */
    private void ensureUniqueTitle(Project project, String title) {
        if (projectRepository.existsByOwner_DeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
                project.getOwner().getDeveloperId(), title, project.getProjectId())) {
            throw new DuplicateResourceException("This owner already has a project titled '" + title + "'");
        }
    }
}
