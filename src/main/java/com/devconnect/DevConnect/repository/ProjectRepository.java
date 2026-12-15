package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    /** Projects owned by a developer (Project.projectOwner -> Developer.id). */
    List<Project> findByProjectOwner_Id(Long developerId);

    /** Same owner + same title conflict rule. */
    Optional<Project> findByProjectOwner_IdAndProjectTitleIgnoreCase(Long developerId, String title);

    /** Skill search over the project's skill names (case-insensitive). */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.skills s WHERE LOWER(s) = LOWER(:skill)")
    List<Project> findProjectsBySkill(@Param("skill") String skill);
}
