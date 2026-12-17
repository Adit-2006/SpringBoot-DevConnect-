package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    boolean existsByProjectTitleIgnoreCaseAndOwnerId(String projectTitle, Long ownerId);

    boolean existsByProjectTitleIgnoreCaseAndOwnerIdAndProjectIdNot(
        String projectTitle,
        Long ownerId,
        Long projectId
    );

    @Query("""
        SELECT DISTINCT p
        FROM Project p
        JOIN p.techStack s
        WHERE LOWER(s.name) = LOWER(:skillName)
    """)
    List<Project> findDistinctBySkillName(@Param("skillName") String skillName);

    @Query("""
        SELECT DISTINCT p
        FROM Project p
        LEFT JOIN p.members m
        WHERE p.owner.id = :developerId OR m.developer.id = :developerId
    """)
    List<Project> findAllByDeveloperId(@Param("developerId") Long developerId);
}
