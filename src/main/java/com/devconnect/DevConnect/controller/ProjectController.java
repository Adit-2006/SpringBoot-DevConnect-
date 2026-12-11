package com.devconnect.DevConnect.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.service.ProjectService;

@RequestMapping("/api/v1/projects")
@RestController
public class ProjectController{

    ProjectService projectService;

    public ProjectController(ProjectService projectService){
        this.projectService = projectService;
    }

    @PostMapping 
    public ResponseEntity<Project> createProject(@RequestBody Project project){
        Project newProject = projectService.createProject(project);
        if (newProject == null){
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(newProject);
    }

    @GetMapping("/{id}") 
    public ResponseEntity<Project> getProject(@PathVariable Long id){
        Project project = projectService.getProjectById(id);
        if (project == null){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(project);
    }

    @GetMapping ("/developers/{id}")
    public ResponseEntity<List<Project>> getProjectByDeveloper(@PathVariable Long id){
        List<Project> projects = projectService.getAllProjectsByDeveloperId(id);
        if (projects == null || projects.isEmpty()){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(projects);
    }

    @GetMapping 
    public  ResponseEntity<List<Project>> getProjects(){
        return ResponseEntity.ok(projectService.getAllProjects());
    }
    
    @GetMapping ("/search")
    public ResponseEntity<List<Project>> getProjectsBySkill(@RequestParam Skill skill){
        List<Project> projects = projectService.getProjectsBySkill(skill);
        if (projects == null || projects.isEmpty()){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(projects);
    }

    @PutMapping ("/{id}")
    public ResponseEntity<Project> replaceProject(@PathVariable Long id, @RequestBody Project project){
        Project newProject = projectService.replaceProject(id, project);
        if (newProject == null){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok().body(newProject);
        
    }

    @PatchMapping ("/{id}")
    public ResponseEntity<Project> updateProject(@PathVariable Long id, @RequestBody Project updatedProject){
        Project project = projectService.updateProject(id, updatedProject);
        if (project == null){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(project);
    }

    

    
}