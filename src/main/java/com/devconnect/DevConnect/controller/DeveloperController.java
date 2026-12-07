package com.devconnect.DevConnect.controller;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.service.DeveloperService;


@RequestMapping("/api/v1/developers")
@RestController
public class DeveloperController {

    DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @GetMapping
    public ResponseEntity<List<Developer>> getDevelopers() {
        List<Developer> allDevelopers = developerService.getAllDevelopers();
        if (allDevelopers == null || allDevelopers.isEmpty()){
            return  ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(allDevelopers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Developer> getDeveloperById(@PathVariable Long id) {
        Optional<Developer> developer = developerService.getDeveloperById(id);
        if (developer.isEmpty()){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(developer.get());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Developer>> getDeveloperBySkill(
            @RequestParam String skill,
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "10") int count) {

        List<Developer> developers =  developerService.getDevelopersBySkill(skill);
        if (developers == null || developers.isEmpty()){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(developers); 
    }   

    @PostMapping
    public ResponseEntity<Developer> createDeveloper(@RequestBody Developer developer) {
        Developer newDeveloper =  developerService.createDeveloper(developer);
        if (newDeveloper == null){
            return  ResponseEntity.status(HttpStatus.CONFLICT).body(newDeveloper);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(newDeveloper);
    }
}