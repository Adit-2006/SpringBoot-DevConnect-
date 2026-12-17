package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.common.ProjectMemberRequestDTO;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.hibernate.validator.constraints.URL;

/**
 * Partial-update request contract for PATCH /api/v1/projects/{id}.
 *
 * Omitted fields leave existing values unchanged (tracked via *Present flags set by Jackson).
 * Explicit null values clear optional nullable fields (githubUrl, techStack/skillIds, members),
 * whereas explicit null on required non-nullable fields (projectTitle, description, ownerId)
 * is rejected with 400 Bad Request.
 */
public class PatchProjectRequestDTO {

    @Size(min = 2, max = 150, message = "Project title must be between 2 and 150 characters")
    private String projectTitle;
    private boolean projectTitlePresent;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;
    private boolean descriptionPresent;

    private Long ownerId;
    private boolean ownerIdPresent;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;
    private boolean githubUrlPresent;

    private List<Long> skillIds;
    private boolean skillIdsPresent;

    private List<String> techStack;
    private boolean techStackPresent;

    private List<ProjectMemberRequestDTO> members;
    private boolean membersPresent;

    public PatchProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
        this.projectTitlePresent = true;
    }

    public boolean isProjectTitlePresent() {
        return projectTitlePresent;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionPresent = true;
    }

    public boolean isDescriptionPresent() {
        return descriptionPresent;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdPresent = true;
    }

    public boolean isOwnerIdPresent() {
        return ownerIdPresent;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlPresent = true;
    }

    public boolean isGithubUrlPresent() {
        return githubUrlPresent;
    }

    public List<Long> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(List<Long> skillIds) {
        this.skillIds = skillIds;
        this.skillIdsPresent = true;
    }

    public boolean isSkillIdsPresent() {
        return skillIdsPresent;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
        this.techStackPresent = true;
    }

    public boolean isTechStackPresent() {
        return techStackPresent;
    }

    public List<ProjectMemberRequestDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequestDTO> members) {
        this.members = members;
        this.membersPresent = true;
    }

    public boolean isMembersPresent() {
        return membersPresent;
    }
}
