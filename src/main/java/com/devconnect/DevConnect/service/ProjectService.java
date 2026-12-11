package com.devconnect.DevConnect.service;

import java.util.List;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;

public interface ProjectService {

    public List<Project> getAllProjects();

    public Project getProjectById(Long projectId);

    public List<Project> getProjectsBySkill(Skill techStack);

    public List<Project> getAllProjectsByDeveloperId(Long ownerId);

    public Project updateProject(Long id, Project updatedProject);

    public Project createProject(Project newProject);

    public Project replaceProject(Long id, Project newProject);
	
}