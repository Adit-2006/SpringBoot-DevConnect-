package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    Optional<Developer> findByEmailIgnoreCase(String email);

    Optional<Developer> findByPhoneNum(String phoneNum);

    boolean existsByEmailIgnoreCaseOrPhoneNum(String email, String phoneNum);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByPhoneNumAndIdNot(String phoneNum, Long id);

    @Query("""
        SELECT DISTINCT d
        FROM Developer d
        JOIN d.skills s
        WHERE LOWER(s.name) = LOWER(:skillName)
    """)
    List<Developer> findDistinctBySkillName(@Param("skillName") String skillName);
}
