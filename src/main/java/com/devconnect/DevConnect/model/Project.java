package com.devconnect.DevConnect.model;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "projects")
public  class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
   	private Long projectId;

    @Column(name = "project_title", nullable = false)
	private String projectTitle;

	@Column(name = "description", nullable = false)
	private String description;

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
	    name = "project_tech_stack",
	    joinColumns = @JoinColumn(name = "project_id"),
		inverseJoinColumns = @JoinColumn(name = "skill_id")
	)
	private List<Skill> techStack;

	
	private Long ownerId;

	@Column(name = "github_url", nullable = false)
	private String githubURL;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAT;

	@OneToMany(mappedBy = "")
	private List<ProjectMember> members;

	

	public Long getProjectId() {
		return projectId;
	}
	public void setProjectId(Long projectId) {
		this.projectId = projectId;
	}
	public String getProjectTitle() {
		return projectTitle;
	}
	public void setProjectTitle(String projectTitle) {
		this.projectTitle = projectTitle;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public List<Skill> getSkills() {
		return techStack;
	}
	public void addSkills(List<Skill> techStack) {
		this.techStack = techStack;
	}
	public Long getOwnerId() {
		return ownerId;
	}
	public void setOwnerId(Long ownerId) {
		this.ownerId = ownerId;
	}
	public String getGithubURL() {
		return githubURL;
	}
	public void setGithubURL(String githubURL) {
		this.githubURL = githubURL;
	}
	public LocalDateTime getCreatedAT() {
		return createdAT;
	}
	public void setCreatedAT(LocalDateTime createdAT) {
		this.createdAT = createdAT;
	}
	public List<ProjectMember> getMembers() {
		return members;
	}
	
	public void addMembers(List<ProjectMember> members) {
	    if (members == null || members.size() == 0){
			return;
		}
	    this.members = members;
	}

	
}