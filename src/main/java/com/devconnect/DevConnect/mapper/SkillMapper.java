package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;
import com.devconnect.DevConnect.model.Skill;

import java.util.Comparator;
import java.util.List;

public final class SkillMapper {

    private SkillMapper() {}

    public static List<SkillSummaryDTO> toSummaries(List<Skill> skills) {
        if (skills == null) {
            return List.of();
        }
        return skills.stream()
                .sorted(Comparator.comparing(Skill::getName))
                .map(s -> new SkillSummaryDTO(s.getId(), s.getName(), s.getCategory()))
                .toList();
    }

    public static List<String> toNames(List<Skill> skills) {
        if (skills == null) {
            return List.of();
        }
        return skills.stream().map(Skill::getName).sorted().toList();
    }
}
