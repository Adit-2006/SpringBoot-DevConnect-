package com.devconnect.DevConnect.service.imp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.devconnect.DevConnect.dto.common.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private SkillRepository skillRepository;

    private ProjectServiceImpl projectService;

    @BeforeEach
    void setUp() {
        ProjectMapper mapper = new ProjectMapper();
        SkillHelper skillHelper = new SkillHelper(skillRepository);
        projectService = new ProjectServiceImpl(
            projectRepository,
            developerRepository,
            mapper,
            skillHelper
        );
    }

    @Test
    void createProject_resolvesOwnerSkillsAndMembers() {
        Developer owner = new Developer("Adit", "adit@example.com", 1L);
        Developer member = new Developer("Maya", "maya@example.com", 2L);
        Skill java = new Skill("Java", "General");
        java.setId(5L);

        CreateProjectRequestDTO req = new CreateProjectRequestDTO();
        req.setProjectTitle("DevConnect");
        req.setDescription("Collaboration API");
        req.setOwnerId(1L);
        req.setGithubUrl("https://github.com/adit/devconnect");
        req.setTechStack(List.of("Java"));
        req.setMembers(List.of(new ProjectMemberRequestDTO(2L, ProjectMemberRole.CONTRIBUTOR)));

        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(developerRepository.findById(2L)).thenReturn(Optional.of(member));
        when(projectRepository.existsByProjectTitleIgnoreCaseAndOwnerId("DevConnect", 1L))
            .thenReturn(false);
        when(skillRepository.findByNameIgnoreCase("Java")).thenReturn(Optional.of(java));
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> {
            Project p = inv.getArgument(0);
            p.setProjectId(100L);
            return p;
        });

        ProjectResponseDTO res = projectService.createProject(req);

        assertEquals(100L, res.getProjectId());
        assertEquals(1L, res.getOwner().getId());
        assertEquals(1, res.getTechStack().size());
        assertEquals(1, res.getMembers().size());
        assertEquals(ProjectMemberRole.CONTRIBUTOR, res.getMembers().get(0).getRole());
    }

    @Test
    void createProject_throwsNotFoundWhenOwnerDoesNotExist() {
        CreateProjectRequestDTO req = new CreateProjectRequestDTO();
        req.setProjectTitle("DevConnect");
        req.setDescription("Collaboration API");
        req.setOwnerId(999L);

        when(developerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> projectService.createProject(req));
    }

    @Test
    void createProject_throwsConflictOnDuplicateTitleForSameOwner() {
        Developer owner = new Developer("Adit", "adit@example.com", 1L);
        CreateProjectRequestDTO req = new CreateProjectRequestDTO();
        req.setProjectTitle("DevConnect");
        req.setDescription("Collaboration API");
        req.setOwnerId(1L);

        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(projectRepository.existsByProjectTitleIgnoreCaseAndOwnerId("DevConnect", 1L))
            .thenReturn(true);

        assertThrows(ConflictException.class, () -> projectService.createProject(req));
    }

    @Test
    void getAllProjectsByDeveloperId_throwsNotFoundIfDeveloperMissing() {
        when(developerRepository.existsById(404L)).thenReturn(false);

        assertThrows(
            ResourceNotFoundException.class,
            () -> projectService.getAllProjectsByDeveloperId(404L)
        );
    }

    @Test
    void patchProject_preservesUntouchedFields() {
        Developer owner = new Developer("Adit", "adit@example.com", 1L);
        Project existing = new Project();
        existing.setProjectId(10L);
        existing.setProjectTitle("DevConnect");
        existing.setDescription("Old desc");
        existing.setGithubUrl("https://github.com/adit/devconnect");
        existing.setOwner(owner);

        PatchProjectRequestDTO patch = new PatchProjectRequestDTO();
        patch.setDescription("New desc");
        patch.setGithubUrl(null);

        when(projectRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

        ProjectResponseDTO res = projectService.updateProject(10L, patch);

        assertEquals("DevConnect", res.getProjectTitle());
        assertEquals("New desc", res.getDescription());
        assertNull(res.getGithubUrl());
        assertEquals(1L, res.getOwner().getId());
    }
}
