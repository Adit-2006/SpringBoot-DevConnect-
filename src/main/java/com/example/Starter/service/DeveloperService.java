package com.example.Starter.service;

import com.example.Starter.model.Developer;

import java.util.List;

public interface DeveloperService {

    /*
     */
    public List<Developer> getAllDevelopers();


    public Developer getDeveloperById(Long developerId);

    public List<Developer> getDevelopersBySkill(String skill);

    public Developer createDeveloper(Developer newDeveloper);

    public Developer getDeveloperByEmail(String email);

    public  Developer getDeveloperByPhone(String phoneNo);




}