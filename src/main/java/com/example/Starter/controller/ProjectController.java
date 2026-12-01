package com.example.Starter.controller;

import java.util.List;
import java.util.Map;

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

import com.example.Starter.model.Project;
import com.example.Starter.service.ProjectService;

@RequestMapping("/api/v1/projects")
@RestController
public class ProjectController{

    ProjectService projectService;

    public ProjectController(ProjectService projectService){
        this.projectService = projectService;
    }

    @GetMapping 
    public  ResponseEntity<List<Project>> getProjects(){
        return projectService.getAllProjects();
    }

    @GetMapping("/{id}") 
    public ResponseEntity<Project> getProject(@PathVariable Long id){
        return projectService.getProjectById(id);
    }

    @GetMapping ("/search")
    public ResponseEntity<List<Project>> getProjectsBySkill(@RequestParam String skill){
        return projectService.getProjectsBySkill(skill);
    }

    @GetMapping ("/developers/{id}")
    public ResponseEntity<List<Project>> getProjectByDeveloper(@PathVariable Long id){
        
    }
    
    @PostMapping 
    public ResponseEntity<Project> createProject(@RequestBody Project project){
        
    }

    @PutMapping ("/{id}")
    public ResponseEntity<Project> replaceProject(@PathVariable Long id, @RequestBody Project project){
        
    }

    @PatchMapping ("/{id}")
    public ResponseEntity<Project> updateProject(@PathVariable Long id, @RequestBody Map<String, Object> updatedProject){
        
    }

    

    
}