package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // ─── Methods Inherited from JpaRepository ────────────────────
    // save, findById, findAll, existsById, deleteById, count ... are used as-is.


    // ─── Derived Query Methods ────────────────────────────────────

    /** SELECT ... FROM developers WHERE developer_email = ? */
    Optional<Developer> findByEmail(String email);

    /** Duplicate check on create: email OR phone already taken by anyone. */
    boolean existsByEmailOrPhoneNumber(String email, String phoneNumber);

    /** Duplicate check on update: email taken by a developer other than the one being updated. */
    boolean existsByEmailAndDeveloperIdNot(String email, Long developerId);

    /** Duplicate check on update: phone taken by a developer other than the one being updated. */
    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);


    // ─── Custom JPQL ──────────────────────────────────────────────

    /**
     * Skill-based search. JPQL uses entity/property names (Developer, skills, name),
     * not table/column names. DISTINCT avoids returning the same developer once per
     * joined skill row.
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s " +
            "WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Developer> findBySkillName(@Param("skillName") String skillName);
}
