package com.devconnect.DevConnect.service;

import java.util.List;

import com.devconnect.DevConnect.model.Project;

public interface ProjectService {

    public List<Project> getAllProjects();

    public Project getProjectById(Long projectId);

    public List<Project> getProjectsBySkill(String skill);

    public List<Project> getAllProjectsForDeveloper(Long ownerId);

    public Project updateProject(Long id, Project updatedProject);

    public Project createProject(Project newProject);

    public Project replaceProject(Long id, Project newProject);
	
}