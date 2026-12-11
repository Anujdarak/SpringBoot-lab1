package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // ─── Derived Query Methods ────────────────────────────────────

    /** Duplicate check on create: the owner already has a project with this title (case-insensitive). */
    boolean existsByOwner_DeveloperIdAndProjectTitleIgnoreCase(Long ownerId, String projectTitle);

    /** Duplicate check on update: same as above, ignoring the project being updated. */
    boolean existsByOwner_DeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
            Long ownerId, String projectTitle, Long projectId);


    // ─── Custom JPQL ──────────────────────────────────────────────

    /** Projects whose tech stack contains the given skill (case-insensitive). */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s " +
            "WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findByTechStackSkillName(@Param("skillName") String skillName);

    /**
     * Projects a developer is involved in: projects they own plus projects they are a
     * member of (through ProjectMember). The LEFT JOIN keeps projects without members,
     * and DISTINCT removes the duplicate rows the join produces.
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId " +
            "OR m.developer.developerId = :developerId")
    List<Project> findAllByDeveloperId(@Param("developerId") Long developerId);
}
