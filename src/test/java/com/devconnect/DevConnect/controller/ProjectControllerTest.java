package com.devconnect.DevConnect.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.devconnect.DevConnect.dto.common.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.service.ProjectService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class ProjectControllerTest {

    @Mock
    private ProjectService projectService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ProjectController(projectService)).build();
    }

    @Test
    void createProject_returns201() throws Exception {
        ProjectResponseDTO res = new ProjectResponseDTO();
        res.setProjectId(10L);
        res.setProjectTitle("DevConnect");
        res.setOwner(new DeveloperSummaryDTO(1L, "Adit", "adit@example.com"));

        when(projectService.createProject(any())).thenReturn(res);

        String body = """
            {
              "projectTitle": "DevConnect",
              "description": "Backend API",
              "ownerId": 1
            }
            """;

        mockMvc
            .perform(
                post("/api/v1/projects")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body)
            )
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.projectId").value(10))
            .andExpect(jsonPath("$.owner.id").value(1));
    }

    @Test
    void getProjectsByDeveloper_returnsListOr404() throws Exception {
        ProjectResponseDTO res = new ProjectResponseDTO();
        res.setProjectId(10L);
        res.setProjectTitle("DevConnect");

        when(projectService.getAllProjectsByDeveloperId(1L)).thenReturn(List.of(res));
        when(projectService.getAllProjectsByDeveloperId(999L))
            .thenThrow(new ResourceNotFoundException("Developer not found"));

        mockMvc
            .perform(get("/api/v1/projects/developers/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].projectId").value(10));

        mockMvc
            .perform(get("/api/v1/projects/developers/999"))
            .andExpect(status().isNotFound());
    }

    @Test
    void searchProjectsBySkill_returns200() throws Exception {
        ProjectResponseDTO res = new ProjectResponseDTO();
        res.setProjectId(10L);
        when(projectService.getProjectsBySkill("Java")).thenReturn(List.of(res));

        mockMvc
            .perform(get("/api/v1/projects/search").param("skill", "Java"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].projectId").value(10));
    }

    @Test
    void putAndPatchProject_workAsExpected() throws Exception {
        ProjectResponseDTO res = new ProjectResponseDTO();
        res.setProjectId(10L);
        res.setProjectTitle("DevConnect v2");

        when(projectService.replaceProject(eq(10L), any())).thenReturn(res);

        String putBody = """
            {
              "projectTitle": "DevConnect v2",
              "description": "Updated",
              "ownerId": 1
            }
            """;

        mockMvc
            .perform(
                put("/api/v1/projects/10")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(putBody)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.projectTitle").value("DevConnect v2"));

        ArgumentCaptor<PatchProjectRequestDTO> captor = ArgumentCaptor.forClass(
            PatchProjectRequestDTO.class
        );
        when(projectService.updateProject(eq(10L), captor.capture())).thenReturn(res);

        String patchBody = """
            {
              "description": "Patched only"
            }
            """;

        mockMvc
            .perform(
                patch("/api/v1/projects/10")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(patchBody)
            )
            .andExpect(status().isOk());

        org.junit.jupiter.api.Assertions.assertTrue(captor.getValue().isDescriptionPresent());
        org.junit.jupiter.api.Assertions.assertFalse(captor.getValue().isProjectTitlePresent());
    }
}
