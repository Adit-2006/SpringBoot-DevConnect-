package com.devconnect.DevConnect.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.cglib.core.Local;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

@Entity 
public class Developer {
    
    private Long id;
    private String name;
    private String email;

    @Column (name = "bio", nullable = false)
    private String bio;

    @Column (name = "phone", nullable = false, unique = true)
    private String phoneNum;

    @ElementCollection (fetch = FetchType.LAZY)
    @CollectionTable (name = "developer_skills",
                      joinColumns = @JoinColumn (name = "id", referencedColumnName = "developer_id"),
                      foreignKey = @ForeignKey (name = "developer_skills_developer_fk")
    )
    private List<String> skills;

    @Column (name = "linkedin_url")
    private String linkedInURL;

    @Column (name = "github_url")
    private String githubInURL;

    @Column (name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column (name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist 
    protected void onCreate(){
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate 
    protected void onUpdate(){
        this.updatedAt = LocalDateTime.now();
    }

    public Developer(String name, String email, Long id){
        this.name = name;
        this.email = email;
        this.id = id;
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
    
        public String getEmail() {
            return email;
        }
    
        public void setEmail(String email) {
            this.email = email;
        }

        public String getPhoneNum() {
            return phoneNum;
        }

        public void setPhoneNum(String phoneNum) {
            this.phoneNum = phoneNum;
        }
    
        public String getBio() {
            return bio;
        }
    
        public void setBio(String bio) {
            this.bio = bio;
        }
    
        public List<String> getSkills() {
            return skills;
        }
    
        // Is this method safe?
        public void setSkills(List<String> skills) {
            if (skills == null) {
                this.skills = skills;
            }
        }
    
        public void addSkill(String skill) {
            if (skills == null) {
                skills = new ArrayList<>();
            }
            this.skills.add(skill);
        }
    
        public void addSkills(List<String> skills) {
            if (skills == null) {
                this.skills = skills;
            } else {
                this.skills.addAll(skills);
            }
        }
    
        public String getLinkedInURL() {
            return linkedInURL;
        }
    
        public void setLinkedInURL(String linkedInURL) {
            this.linkedInURL = linkedInURL;
        }
    
        public String getGithubInURL() {
            return githubInURL;
        }
    
        public void setGithubInURL(String githubInURL) {
            this.githubInURL = githubInURL;
        }
    
    //     public Double getYearsOfExperience() {
    //         return yearsOfExperience;
    //     }
    // 
    //     public void setYearsOfExperience(Double yearsOfExperience) {
    //         this.yearsOfExperience = yearsOfExperience;
    //     }
    
        public LocalDateTime getCreatedAt() {
            return createdAt;
        }
    
    //     public String getCity() {
    //         return city;
    //     }
    // 
    //     public void setCity(String city) {
    //         this.city = city;
    //     }
}
	 