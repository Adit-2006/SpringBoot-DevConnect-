package com.devconnect.DevConnect.service.imp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DeveloperServiceImplTest {

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private SkillRepository skillRepository;

    private DeveloperServiceImpl developerService;

    @BeforeEach
    void setUp() {
        DeveloperMapper mapper = new DeveloperMapper();
        SkillHelper skillHelper = new SkillHelper(skillRepository);
        developerService = new DeveloperServiceImpl(developerRepository, mapper, skillHelper);
    }

    @Test
    void createDeveloper_mapsAndSavesSuccessfully() {
        CreateDeveloperRequestDTO req = new CreateDeveloperRequestDTO();
        req.setName("Adit");
        req.setEmail("adit@example.com");
        req.setPhoneNumber("+919876543210");
        req.setBio("Java backend dev");
        req.setGithubUrl("https://github.com/adit");
        req.setSkills(List.of("Java"));

        Skill javaSkill = new Skill("Java", "General");
        javaSkill.setId(1L);

        when(developerRepository.existsByEmailIgnoreCaseOrPhoneNum("adit@example.com", "+919876543210"))
            .thenReturn(false);
        when(skillRepository.findByNameIgnoreCase("Java")).thenReturn(Optional.of(javaSkill));
        when(developerRepository.save(any(Developer.class))).thenAnswer(inv -> {
            Developer d = inv.getArgument(0);
            d.setId(10L);
            return d;
        });

        DeveloperResponseDTO res = developerService.createDeveloper(req);

        assertEquals(10L, res.getId());
        assertEquals("Adit", res.getName());
        assertEquals("adit@example.com", res.getEmail());
        assertEquals(1, res.getSkills().size());
        assertEquals("Java", res.getSkills().get(0).getName());
    }

    @Test
    void createDeveloper_throwsConflictOnDuplicateEmailOrPhone() {
        CreateDeveloperRequestDTO req = new CreateDeveloperRequestDTO();
        req.setName("Adit");
        req.setEmail("adit@example.com");
        req.setPhoneNumber("+919876543210");
        req.setBio("Bio");

        when(developerRepository.existsByEmailIgnoreCaseOrPhoneNum("adit@example.com", "+919876543210"))
            .thenReturn(true);

        assertThrows(ConflictException.class, () -> developerService.createDeveloper(req));
    }

    @Test
    void getDeveloperById_throwsNotFoundWhenMissing() {
        when(developerRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> developerService.getDeveloperById(99L));
    }

    @Test
    void patchDeveloper_preservesOmittedFieldsAndClearsExplicitNullNullableFields() {
        Developer existing = new Developer();
        existing.setId(1L);
        existing.setName("Original Name");
        existing.setEmail("orig@example.com");
        existing.setPhoneNum("+919876543210");
        existing.setBio("Original bio");
        existing.setGithubInURL("https://github.com/orig");
        existing.setLinkedInURL("https://linkedin.com/in/orig");
        existing.setYearsOfExperience(3.0);

        PatchDeveloperRequestDTO patch = new PatchDeveloperRequestDTO();
        patch.setBio("Updated bio");
        patch.setGithubUrl(null); // explicit null clears nullable field

        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(developerRepository.save(any(Developer.class))).thenAnswer(inv -> inv.getArgument(0));

        DeveloperResponseDTO res = developerService.updateDeveloper(1L, patch);

        assertEquals("Original Name", res.getName());
        assertEquals("orig@example.com", res.getEmail());
        assertEquals("Updated bio", res.getBio());
        assertNull(res.getGithubUrl());
        assertEquals("https://linkedin.com/in/orig", res.getLinkedInUrl());
        assertEquals(3.0, res.getYearsOfExperience());
    }

    @Test
    void patchDeveloper_rejectsExplicitNullOnRequiredField() {
        Developer existing = new Developer();
        existing.setId(1L);
        existing.setName("Original Name");
        existing.setEmail("orig@example.com");
        existing.setPhoneNum("+919876543210");
        existing.setBio("Original bio");

        PatchDeveloperRequestDTO patch = new PatchDeveloperRequestDTO();
        patch.setName(null);

        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));

        assertThrows(BadRequestException.class, () -> developerService.updateDeveloper(1L, patch));
    }

    @Test
    void replaceDeveloper_replacesOptionalFieldsAndPreservesId() {
        Developer existing = new Developer();
        existing.setId(1L);
        existing.setName("Old");
        existing.setEmail("old@example.com");
        existing.setPhoneNum("+919876543210");
        existing.setBio("Old bio");
        existing.setGithubInURL("https://github.com/old");

        UpdateDeveloperRequestDTO put = new UpdateDeveloperRequestDTO();
        put.setName("New");
        put.setEmail("new@example.com");
        put.setPhoneNumber("+919876543210");
        put.setBio("New bio");
        put.setGithubUrl(null);

        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(developerRepository.existsByEmailIgnoreCaseAndIdNot("new@example.com", 1L))
            .thenReturn(false);
        when(developerRepository.existsByPhoneNumAndIdNot("+919876543210", 1L))
            .thenReturn(false);
        when(developerRepository.save(any(Developer.class))).thenAnswer(inv -> inv.getArgument(0));

        DeveloperResponseDTO res = developerService.replaceDeveloper(1L, put);

        assertEquals(1L, res.getId());
        assertEquals("New", res.getName());
        assertNull(res.getGithubUrl());
        assertEquals(0, res.getSkills().size());
    }
}
