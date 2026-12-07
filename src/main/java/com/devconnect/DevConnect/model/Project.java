package com.devconnect.DevConnect.model;

import java.time.LocalDateTime;
import java.util.List;


public  class Project {

    
   	private Long projectId;
	private String projectTitle;
	private String description;
	private List<String> skills;
	private Long ownerId;
	private String githubURL;
	private LocalDateTime createdAT;
	private List<Long> members;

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
	public List<String> getSkills() {
		return skills;
	}
	public void setSkills(List<String> skills) {
		this.skills = skills;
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
	public List<Long> getMembers() {
		return members;
	}
	public void setMembers(List<Long> members) {
		this.members = members;
	}

	
}