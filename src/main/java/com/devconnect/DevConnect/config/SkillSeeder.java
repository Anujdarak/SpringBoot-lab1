package com.devconnect.DevConnect.config;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * The API has no skill endpoints yet, so seed a starter catalogue once (only when the
 * skills table is empty) so developers/projects can reference skill IDs.
 */
@Component
public class SkillSeeder implements CommandLineRunner {

    private final SkillRepository skillRepository;

    public SkillSeeder(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    public void run(String... args) {
        if (skillRepository.count() > 0) {
            return;
        }
        skillRepository.saveAll(List.of(
                new Skill("Java", "Language"),
                new Skill("Python", "Language"),
                new Skill("JavaScript", "Language"),
                new Skill("Spring Boot", "Framework"),
                new Skill("React", "Framework"),
                new Skill("PostgreSQL", "Database"),
                new Skill("Docker", "DevOps")
        ));
    }
}
