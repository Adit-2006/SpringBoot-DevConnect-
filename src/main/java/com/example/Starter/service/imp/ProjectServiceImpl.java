package com.example.Starter.service.imp;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import com.example.Starter.model.Project;
import com.example.Starter.service.ProjectService;

public class ProjectServiceImpl implements ProjectService{

    
    private final Map<Long, Project> projectStore = new ConcurrentHashMap<>();
    private  final AtomicLong counter = new AtomicLong(1);

    @Override 
    public List<Project> getAllProjects(){
        return new ArrayList<>(projectStore.values());
    }

    @Override 
    public List<Project> getAllProjectsForDeveloper(Long ownerId){
        List<Project> projectsOfOwner = new ArrayList<>();
        for (Project project : projectStore.values()){
            if (project.getOwnerId() == ownerId){
                projectsOfOwner.add(project);
            }
        }
        return  projectsOfOwner;
    }

    @Override 
    public Project getProjectById(Long projectId){
        if (!projectStore.containsKey(projectId)){
            return  null;
        }
        return  projectStore.get(projectId);
    }

    @Override 
    public List<Project> getProjectsBySkill(String skill){
        List<Project> projectsWithSkill = new ArrayList<>();
        for (Project project : projectStore.values()){
            if (project.getSkills().contains(skill)){
                projectsWithSkill.add(project);
            }
        }
        return projectsWithSkill;
    }

    @Override 
    public Project updateProject(Long projectId, Project project){
        
    }

    @Override 
    public Project createProject(Project newProject){
        
    }

    @Override 
    public Project replaceProject(Long id, Project project){
            
    }
    
}