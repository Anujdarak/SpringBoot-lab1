package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        if (developerRepository.existsByEmailOrPhoneNumber(request.email(), request.phoneNumber())) {
            throw new DuplicateResourceException("A developer with this email or phone number already exists");
        }

        Developer developer = DeveloperMapper.toNewEntity(request);
        developer.setSkills(skillResolver.resolve(request.skillIds()));

        return DeveloperMapper.toResponse(developerRepository.save(developer));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(DeveloperMapper::toSummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        return DeveloperMapper.toResponse(findDeveloper(developerId));
    }

    @Override
    public DeveloperResponseDTO replaceDeveloper(Long developerId, ReplaceDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);
        ensureUnique(developerId, request.email(), request.phoneNumber());

        DeveloperMapper.replace(developer, request);
        developer.setSkills(skillResolver.resolve(request.skillIds()));

        // saveAndFlush so @PreUpdate runs now and the returned updatedAt is current
        return DeveloperMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    @Override
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);
        ensureUnique(developerId, request.email(), request.phoneNumber());

        DeveloperMapper.patch(developer, request);
        if (request.skillIds() != null) {
            developer.setSkills(skillResolver.resolve(request.skillIds()));
        }

        return DeveloperMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryDTO> getDevelopersBySkill(String skill) {
        return developerRepository.findBySkillName(skill.trim()).stream()
                .map(DeveloperMapper::toSummary)
                .toList();
    }

    private Developer findDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id " + developerId));
    }

    /** Email and phone must stay unique across developers; null means "not being changed". */
    private void ensureUnique(Long developerId, String email, String phoneNumber) {
        if (email != null && developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
            throw new DuplicateResourceException("Email is already used by another developer");
        }
        if (phoneNumber != null && developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new DuplicateResourceException("Phone number is already used by another developer");
        }
    }
}
