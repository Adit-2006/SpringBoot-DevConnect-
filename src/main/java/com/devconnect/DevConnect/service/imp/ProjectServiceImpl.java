package com.devconnect.DevConnect.service.imp;

import com.devconnect.DevConnect.dto.common.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;
    private final SkillHelper skillHelper;

    public ProjectServiceImpl(
        ProjectRepository projectRepository,
        DeveloperRepository developerRepository,
        ProjectMapper projectMapper,
        SkillHelper skillHelper
    ) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
        this.skillHelper = skillHelper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectMapper.toResponseDTOList(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        Project project = findProjectOrThrow(projectId);
        return projectMapper.toResponseDTO(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Skill query parameter must not be blank");
        }
        List<Project> projects = projectRepository.findDistinctBySkillName(skill.trim());
        return projectMapper.toResponseDTOList(projects);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id: " + developerId);
        }
        List<Project> projects = projectRepository.findAllByDeveloperId(developerId);
        return projectMapper.toResponseDTOList(projects);
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO createProjectRequestDTO) {
        if (createProjectRequestDTO == null) {
            throw new BadRequestException("Request body must not be null");
        }
        validateRequiredFields(
            createProjectRequestDTO.getProjectTitle(),
            createProjectRequestDTO.getDescription(),
            createProjectRequestDTO.getOwnerId()
        );

        String title = createProjectRequestDTO.getProjectTitle().trim();
        Developer owner = findDeveloperOrThrow(createProjectRequestDTO.getOwnerId());

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerId(title, owner.getId())) {
            throw new ConflictException(
                "A project with this title already exists for owner id: " + owner.getId()
            );
        }

        List<Skill> resolvedTechStack = skillHelper.resolveSkills(
            createProjectRequestDTO.getSkillIds(),
            createProjectRequestDTO.getTechStack()
        );

        List<ProjectMember> resolvedMembers = buildMembersForNewProject(
            createProjectRequestDTO.getMembers()
        );

        Project project = projectMapper.toEntity(
            createProjectRequestDTO,
            owner,
            resolvedTechStack,
            resolvedMembers
        );
        Project savedProject = projectRepository.save(project);
        return projectMapper.toResponseDTO(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(
        Long projectId,
        UpdateProjectRequestDTO updateProjectRequestDTO
    ) {
        if (updateProjectRequestDTO == null) {
            throw new BadRequestException("Request body must not be null");
        }
        Project existing = findProjectOrThrow(projectId);

        validateRequiredFields(
            updateProjectRequestDTO.getProjectTitle(),
            updateProjectRequestDTO.getDescription(),
            updateProjectRequestDTO.getOwnerId()
        );

        String title = updateProjectRequestDTO.getProjectTitle().trim();
        Developer owner = findDeveloperOrThrow(updateProjectRequestDTO.getOwnerId());

        if (
            projectRepository.existsByProjectTitleIgnoreCaseAndOwnerIdAndProjectIdNot(
                title,
                owner.getId(),
                projectId
            )
        ) {
            throw new ConflictException(
                "Another project with this title already exists for owner id: " + owner.getId()
            );
        }

        List<Skill> resolvedTechStack = skillHelper.resolveSkills(
            updateProjectRequestDTO.getSkillIds(),
            updateProjectRequestDTO.getTechStack()
        );

        existing.setProjectTitle(title);
        existing.setDescription(updateProjectRequestDTO.getDescription().trim());
        existing.setGithubUrl(trimToNull(updateProjectRequestDTO.getGithubUrl()));
        existing.setOwner(owner);
        existing.setTechStack(resolvedTechStack);
        reconcileMembers(existing, updateProjectRequestDTO.getMembers());

        Project savedProject = projectRepository.save(existing);
        return projectMapper.toResponseDTO(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(
        Long projectId,
        PatchProjectRequestDTO patchProjectRequestDTO
    ) {
        if (patchProjectRequestDTO == null) {
            throw new BadRequestException("Request body must not be null");
        }
        Project existing = findProjectOrThrow(projectId);

        projectMapper.applyPartialUpdate(existing, patchProjectRequestDTO);

        if (patchProjectRequestDTO.isOwnerIdPresent()) {
            if (patchProjectRequestDTO.getOwnerId() == null) {
                throw new BadRequestException("Owner ID cannot be null");
            }
            Developer newOwner = findDeveloperOrThrow(patchProjectRequestDTO.getOwnerId());
            existing.setOwner(newOwner);
        }

        if (
            patchProjectRequestDTO.isProjectTitlePresent() ||
            patchProjectRequestDTO.isOwnerIdPresent()
        ) {
            if (
                projectRepository.existsByProjectTitleIgnoreCaseAndOwnerIdAndProjectIdNot(
                    existing.getProjectTitle(),
                    existing.getOwner().getId(),
                    projectId
                )
            ) {
                throw new ConflictException(
                    "Another project with this title already exists for owner id: " +
                    existing.getOwner().getId()
                );
            }
        }

        if (
            patchProjectRequestDTO.isSkillIdsPresent() ||
            patchProjectRequestDTO.isTechStackPresent()
        ) {
            List<Skill> resolvedTechStack = skillHelper.resolveSkills(
                patchProjectRequestDTO.getSkillIds(),
                patchProjectRequestDTO.getTechStack()
            );
            existing.setTechStack(resolvedTechStack);
        }

        if (patchProjectRequestDTO.isMembersPresent()) {
            reconcileMembers(existing, patchProjectRequestDTO.getMembers());
        }

        Project savedProject = projectRepository.save(existing);
        return projectMapper.toResponseDTO(savedProject);
    }

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository
            .findById(projectId)
            .orElseThrow(() ->
                new ResourceNotFoundException("Project not found with id: " + projectId)
            );
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository
            .findById(developerId)
            .orElseThrow(() ->
                new ResourceNotFoundException("Developer not found with id: " + developerId)
            );
    }

    private List<ProjectMember> buildMembersForNewProject(
        List<ProjectMemberRequestDTO> memberRequests
    ) {
        List<ProjectMember> members = new ArrayList<>();
        if (memberRequests == null || memberRequests.isEmpty()) {
            return members;
        }
        Map<Long, ProjectMemberRole> desiredByDevId = resolveDesiredMembers(memberRequests);
        for (Map.Entry<Long, ProjectMemberRole> entry : desiredByDevId.entrySet()) {
            Developer dev = findDeveloperOrThrow(entry.getKey());
            ProjectMember member = new ProjectMember();
            member.setDeveloper(dev);
            member.setRole(entry.getValue());
            members.add(member);
        }
        return members;
    }

    private void reconcileMembers(
        Project existing,
        List<ProjectMemberRequestDTO> memberRequests
    ) {
        Map<Long, ProjectMemberRole> desiredByDevId = resolveDesiredMembers(memberRequests);

        List<ProjectMember> currentMembers = existing.getMembers();
        if (currentMembers == null) {
            currentMembers = new ArrayList<>();
            existing.setMembers(currentMembers);
        }

        Map<Long, ProjectMember> existingByDevId = new LinkedHashMap<>();
        Iterator<ProjectMember> iterator = currentMembers.iterator();
        while (iterator.hasNext()) {
            ProjectMember member = iterator.next();
            Long devId = member.getDeveloper().getId();
            if (!desiredByDevId.containsKey(devId)) {
                iterator.remove();
            } else {
                existingByDevId.put(devId, member);
            }
        }

        for (Map.Entry<Long, ProjectMemberRole> entry : desiredByDevId.entrySet()) {
            Long devId = entry.getKey();
            ProjectMemberRole role = entry.getValue();
            ProjectMember existingMember = existingByDevId.get(devId);
            if (existingMember != null) {
                existingMember.setRole(role);
            } else {
                Developer dev = findDeveloperOrThrow(devId);
                ProjectMember newMember = new ProjectMember(dev, existing, role);
                currentMembers.add(newMember);
            }
        }
    }

    private Map<Long, ProjectMemberRole> resolveDesiredMembers(
        List<ProjectMemberRequestDTO> memberRequests
    ) {
        Map<Long, ProjectMemberRole> desiredByDevId = new LinkedHashMap<>();
        if (memberRequests == null) {
            return desiredByDevId;
        }
        for (ProjectMemberRequestDTO req : memberRequests) {
            if (req == null || req.getDeveloperId() == null) {
                throw new BadRequestException("Member developerId must not be null");
            }
            if (desiredByDevId.containsKey(req.getDeveloperId())) {
                throw new ConflictException(
                    "Duplicate developerId in project members: " + req.getDeveloperId()
                );
            }
            ProjectMemberRole role =
                req.getRole() != null ? req.getRole() : ProjectMemberRole.CONTRIBUTOR;
            desiredByDevId.put(req.getDeveloperId(), role);
        }
        return desiredByDevId;
    }

    private void validateRequiredFields(String title, String description, Long ownerId) {
        if (title == null || title.isBlank()) {
            throw new BadRequestException("Project title is required and must not be blank");
        }
        if (description == null || description.isBlank()) {
            throw new BadRequestException("Description is required and must not be blank");
        }
        if (ownerId == null) {
            throw new BadRequestException("Owner ID is required");
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
