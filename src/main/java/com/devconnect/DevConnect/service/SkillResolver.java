package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Resolves client-supplied skill IDs into managed Skill entities, shared by both services. */
@Component
public class SkillResolver {

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    /**
     * @return the skills for the given IDs (duplicates removed); empty list for null/empty input
     * @throws ResourceNotFoundException if any ID does not exist
     */
    public List<Skill> resolve(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> requested = new LinkedHashSet<>(skillIds);
        if (requested.contains(null)) {
            throw new ResourceNotFoundException("Skill IDs must not contain null");
        }
        List<Skill> found = skillRepository.findAllById(requested);
        if (found.size() != requested.size()) {
            Set<Long> missing = new LinkedHashSet<>(requested);
            found.forEach(s -> missing.remove(s.getId()));
            throw new ResourceNotFoundException("Skill(s) not found: " + missing);
        }
        return new ArrayList<>(found);
    }
}
