package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.common.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.common.ProjectMemberSummaryDTO;
import com.devconnect.DevConnect.dto.common.SkillSummaryDTO;
import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {

    public ProjectResponseDTO toResponseDTO(Project project) {
        if (project == null) {
            return null;
        }
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.setProjectId(project.getProjectId());
        dto.setProjectTitle(project.getProjectTitle());
        dto.setDescription(project.getDescription());
        dto.setGithubUrl(project.getGithubUrl());
        dto.setOwner(toDeveloperSummary(project.getOwner()));
        dto.setTechStack(toSkillSummaries(project.getTechStack()));
        dto.setMembers(toMemberSummaries(project.getMembers()));
        dto.setCreatedAt(project.getCreatedAt());
        return dto;
    }

    public List<ProjectResponseDTO> toResponseDTOList(List<Project> projects) {
        if (projects == null) {
            return Collections.emptyList();
        }
        return projects.stream().map(this::toResponseDTO).toList();
    }

    public Project toEntity(
        CreateProjectRequestDTO dto,
        Developer owner,
        List<Skill> resolvedTechStack,
        List<ProjectMember> resolvedMembers
    ) {
        Project project = new Project();
        project.setProjectTitle(dto.getProjectTitle().trim());
        project.setDescription(dto.getDescription().trim());
        project.setGithubUrl(trimToNull(dto.getGithubUrl()));
        project.setOwner(owner);
        project.setTechStack(resolvedTechStack);
        project.setMembers(resolvedMembers);
        return project;
    }

    public void applyFullUpdate(
        Project existing,
        UpdateProjectRequestDTO dto,
        Developer owner,
        List<Skill> resolvedTechStack,
        List<ProjectMember> resolvedMembers
    ) {
        existing.setProjectTitle(dto.getProjectTitle().trim());
        existing.setDescription(dto.getDescription().trim());
        existing.setGithubUrl(trimToNull(dto.getGithubUrl()));
        existing.setOwner(owner);
        existing.setTechStack(resolvedTechStack);
        existing.setMembers(resolvedMembers);
    }

    public void applyPartialUpdate(Project existing, PatchProjectRequestDTO dto) {
        if (dto.isProjectTitlePresent()) {
            if (dto.getProjectTitle() == null || dto.getProjectTitle().isBlank()) {
                throw new BadRequestException("Project title cannot be null or blank");
            }
            existing.setProjectTitle(dto.getProjectTitle().trim());
        }
        if (dto.isDescriptionPresent()) {
            if (dto.getDescription() == null || dto.getDescription().isBlank()) {
                throw new BadRequestException("Description cannot be null or blank");
            }
            existing.setDescription(dto.getDescription().trim());
        }
        if (dto.isGithubUrlPresent()) {
            existing.setGithubUrl(trimToNull(dto.getGithubUrl()));
        }
    }

    private DeveloperSummaryDTO toDeveloperSummary(Developer owner) {
        if (owner == null) {
            return null;
        }
        return new DeveloperSummaryDTO(owner.getId(), owner.getName(), owner.getEmail());
    }

    private List<SkillSummaryDTO> toSkillSummaries(List<Skill> skills) {
        if (skills == null) {
            return Collections.emptyList();
        }
        return skills
            .stream()
            .map(s -> new SkillSummaryDTO(s.getId(), s.getName(), s.getCategory()))
            .toList();
    }

    private List<ProjectMemberSummaryDTO> toMemberSummaries(List<ProjectMember> members) {
        if (members == null) {
            return Collections.emptyList();
        }
        return members
            .stream()
            .map(member ->
                new ProjectMemberSummaryDTO(
                    member.getDeveloper().getId(),
                    member.getDeveloper().getName(),
                    member.getDeveloper().getEmail(),
                    member.getRole(),
                    member.getJoinedAt()
                )
            )
            .toList();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
