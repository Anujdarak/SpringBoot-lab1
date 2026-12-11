package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.*;

import java.util.List;

public interface DeveloperService {

    DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request);

    List<DeveloperSummaryDTO> getAllDevelopers();

    DeveloperResponseDTO getDeveloperById(Long developerId);

    DeveloperResponseDTO replaceDeveloper(Long developerId, ReplaceDeveloperRequestDTO request);

    DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request);

    List<DeveloperSummaryDTO> getDevelopersBySkill(String skill);
}
