package com.devconnect.DevConnect.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table (name = "skills", uniqueConstraints = @UniqueConstraint (columnNames = "name", name = "uk_skills_name"))
public class Skill {
	@Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (nullable = false, length = 100)
    private String name;

    @Column (nullable = false, length = 100)
    private String category;

    @ManyToMany (mappedBy = "skills")
    @JsonIgnore 
    private List<Developer> devlopers = new ArrayList<>();

    @ManyToMany(mappedBy = "techStack")
    @JsonIgnore
    private final List<Project> projects = new ArrayList<>();
    
    public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public List<Developer> getDevlopers() {
		return devlopers;
	}

	public void setDevlopers(List<Developer> devlopers) {
		this.devlopers = devlopers;
	}

	public List<Project> getProjects() {
		return projects;
	}
}