package com.devconnect.DevConnect.service.imp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.service.ProjectService;

@Service
public class ProjectServiceImpl implements ProjectService{

    
    private final Map<Long, Project> projectStore = new ConcurrentHashMap<>();
    private  final AtomicLong counter = new AtomicLong(1);

    @Override 
    public List<Project> getAllProjects(){
        return new ArrayList<>(projectStore.values());
    }

    @Override 
    public List<Project> getAllProjectsByDeveloperId(Long ownerId){
        List<Project> projectsOfOwner = new ArrayList<>();
        for (Project project : projectStore.values()){
            if (Objects.equals(project.getOwnerId(), ownerId)){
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
    public List<Project> getProjectsBySkill(Skill techStack){
        List<Project> projectsWithSkill = new ArrayList<>();
        for (Project project : projectStore.values()){
            if (project.getSkills() != null && project.getSkills().contains(techStack)){
                projectsWithSkill.add(project);
            }
        }
        return projectsWithSkill;
    }

    @Override 
    public Project updateProject(Long projectId, Project project){
        if (project == null || !projectStore.containsKey(projectId)){
            return null;
        }
        Project existing = projectStore.get(projectId);
        if (project.getProjectTitle() != null){
            existing.setProjectTitle(project.getProjectTitle());
        }
        if (project.getDescription() != null){
            existing.setDescription(project.getDescription());
        }
        if (project.getSkills() != null){
            existing.setSkills(project.getSkills());
        }
        if (project.getOwnerId() != null){
            existing.setOwnerId(project.getOwnerId());
        }
        if (project.getGithubURL() != null){
            existing.setGithubURL(project.getGithubURL());
        }
        if (project.getCreatedAT() != null){
            existing.setCreatedAT(project.getCreatedAT());
        }
        if (project.getMembers() != null){
            existing.setMembers(project.getMembers());
        }
        return existing;
    }

    @Override 
    public Project createProject(Project newProject){
        if (newProject == null){
            return null;
        }
        newProject.setProjectId(counter.getAndIncrement());
        if (newProject.getCreatedAT() == null){
            newProject.setCreatedAT(LocalDateTime.now());
        }
        projectStore.put(newProject.getProjectId(), newProject);
        return newProject;
    }

    @Override 
    public Project replaceProject(Long id, Project project){
        if (project == null || !projectStore.containsKey(id)){
            return null;
        }
        Project existing = projectStore.get(id);
        project.setProjectId(id);
        if (project.getCreatedAT() == null){
            project.setCreatedAT(existing.getCreatedAT());
        }
        projectStore.put(id, project);
        return project;
    }
    
}