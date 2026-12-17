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

import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.service.DeveloperService;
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
class DeveloperControllerTest {

    @Mock
    private DeveloperService developerService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new DeveloperController(developerService)).build();
    }

    @Test
    void createDeveloper_returns201() throws Exception {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.setId(1L);
        response.setName("Adit");
        response.setEmail("adit@example.com");

        when(developerService.createDeveloper(any())).thenReturn(response);

        String body = """
            {
              "name": "Adit",
              "email": "adit@example.com",
              "phoneNumber": "+919876543210",
              "bio": "Backend developer"
            }
            """;

        mockMvc
            .perform(
                post("/api/v1/developers")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body)
            )
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.name").value("Adit"));
    }

    @Test
    void createDeveloper_returns409OnConflict() throws Exception {
        when(developerService.createDeveloper(any()))
            .thenThrow(new ConflictException("Duplicate email"));

        String body = """
            {
              "name": "Adit",
              "email": "adit@example.com",
              "phoneNumber": "+919876543210",
              "bio": "Backend developer"
            }
            """;

        mockMvc
            .perform(
                post("/api/v1/developers")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body)
            )
            .andExpect(status().isConflict());
    }

    @Test
    void getDeveloperById_returns404WhenMissing() throws Exception {
        when(developerService.getDeveloperById(99L))
            .thenThrow(new ResourceNotFoundException("Not found"));

        mockMvc.perform(get("/api/v1/developers/99")).andExpect(status().isNotFound());
    }

    @Test
    void searchDevelopers_returnsList() throws Exception {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.setId(1L);
        response.setName("Adit");
        when(developerService.getDevelopersBySkill("Java")).thenReturn(List.of(response));

        mockMvc
            .perform(get("/api/v1/developers/search").param("skill", "Java"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void putDeveloper_returns200() throws Exception {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.setId(1L);
        response.setName("Updated");
        when(developerService.replaceDeveloper(eq(1L), any())).thenReturn(response);

        String body = """
            {
              "name": "Updated",
              "email": "adit@example.com",
              "phoneNumber": "+919876543210",
              "bio": "Updated bio"
            }
            """;

        mockMvc
            .perform(
                put("/api/v1/developers/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Updated"));
    }

    @Test
    void patchDeveloper_tracksOmittedVsExplicitNullFields() throws Exception {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.setId(1L);
        response.setBio("Patched bio");

        ArgumentCaptor<PatchDeveloperRequestDTO> captor = ArgumentCaptor.forClass(
            PatchDeveloperRequestDTO.class
        );
        when(developerService.updateDeveloper(eq(1L), captor.capture())).thenReturn(response);

        String body = """
            {
              "bio": "Patched bio",
              "githubUrl": null
            }
            """;

        mockMvc
            .perform(
                patch("/api/v1/developers/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.bio").value("Patched bio"));

        PatchDeveloperRequestDTO captured = captor.getValue();
        org.junit.jupiter.api.Assertions.assertTrue(captured.isBioPresent());
        org.junit.jupiter.api.Assertions.assertTrue(captured.isGithubUrlPresent());
        org.junit.jupiter.api.Assertions.assertFalse(captured.isNamePresent());
        org.junit.jupiter.api.Assertions.assertFalse(captured.isSkillsPresent());
    }
}
