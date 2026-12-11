package com.devconnect.DevConnect.repository;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;

@Repository 
public interface DeveloperRepository extends JpaRepository<Developer, Long>{
    

    Optional<Developer> findByEmail(String email);

    public boolean existsByEmailOrPhoneNumber(String email, Integer phone);


    @Query ("SELECT DISTINCT d FROM Develooper d JOIN d.skills s WHERE LOWER(s) = LOWER(:skillName)")
    public List<Developer> getDeveloperBySkill(@Param("skillName") Skill skill);

    @Query (value = "SELECT COUNT(*) FROM developers where email = :email AND" + "phoneNumber = :phoneNumber ", nativeQuery = true)
    Optional<Developer> findByEmailAndPhoneNumber(String email, String phoneNumber);

    
}