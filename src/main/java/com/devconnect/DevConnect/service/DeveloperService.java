package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;

import java.util.List;
import java.util.Optional;

public interface DeveloperService {

    /*
     */
    public List<Developer> getAllDevelopers();


    public Optional<Developer> getDeveloperById(Long developerId);

    public List<Developer> getDevelopersBySkill(Skill skill);

    public Developer createDeveloper(Developer newDeveloper);

    public Developer getDeveloperByEmail(String email);

    public  Developer getDeveloperByPhone(String phoneNo);




}