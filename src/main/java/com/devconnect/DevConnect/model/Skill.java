package com.devconnect.DevConnect.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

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
    private List<Developer> deevlopers = new ArrayList<>();

    public Skill(){}

    public Skill(String name, String category){
        this.name = name;
        this.category = category;
    }
    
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
	};

    
	
}