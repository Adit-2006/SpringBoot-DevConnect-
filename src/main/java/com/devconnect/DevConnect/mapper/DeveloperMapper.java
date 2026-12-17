package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.common.SkillSummaryDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class DeveloperMapper {

    public DeveloperResponseDTO toResponseDTO(Developer developer) {
        if (developer == null) {
            return null;
        }
        DeveloperResponseDTO dto = new DeveloperResponseDTO();
        dto.setId(developer.getId());
        dto.setName(developer.getName());
        dto.setEmail(developer.getEmail());
        dto.setPhoneNumber(developer.getPhoneNum());
        dto.setBio(developer.getBio());
        dto.setGithubUrl(developer.getGithubInURL());
        dto.setLinkedInUrl(developer.getLinkedInURL());
        dto.setYearsOfExperience(developer.getYearsOfExperience());
        dto.setSkills(toSkillSummaries(developer.getSkills()));
        dto.setCreatedAt(developer.getCreatedAt());
        dto.setUpdatedAt(developer.getUpdatedAt());
        return dto;
    }

    public List<DeveloperResponseDTO> toResponseDTOList(List<Developer> developers) {
        if (developers == null) {
            return Collections.emptyList();
        }
        return developers.stream().map(this::toResponseDTO).toList();
    }

    public Developer toEntity(CreateDeveloperRequestDTO dto, List<Skill> resolvedSkills) {
        Developer developer = new Developer();
        developer.setName(dto.getName().trim());
        developer.setEmail(dto.getEmail().trim());
        developer.setPhoneNum(dto.getPhoneNumber().trim());
        developer.setBio(dto.getBio().trim());
        developer.setGithubInURL(trimToNull(dto.getGithubUrl()));
        developer.setLinkedInURL(trimToNull(dto.getLinkedInUrl()));
        developer.setYearsOfExperience(dto.getYearsOfExperience());
        developer.setSkills(resolvedSkills);
        return developer;
    }

    public void applyFullUpdate(
        Developer existing,
        UpdateDeveloperRequestDTO dto,
        List<Skill> resolvedSkills
    ) {
        existing.setName(dto.getName().trim());
        existing.setEmail(dto.getEmail().trim());
        existing.setPhoneNum(dto.getPhoneNumber().trim());
        existing.setBio(dto.getBio().trim());
        existing.setGithubInURL(trimToNull(dto.getGithubUrl()));
        existing.setLinkedInURL(trimToNull(dto.getLinkedInUrl()));
        existing.setYearsOfExperience(dto.getYearsOfExperience());
        existing.setSkills(resolvedSkills);
    }

    public void applyPartialUpdate(Developer existing, PatchDeveloperRequestDTO dto) {
        if (dto.isNamePresent()) {
            if (dto.getName() == null || dto.getName().isBlank()) {
                throw new BadRequestException("Name cannot be null or blank");
            }
            existing.setName(dto.getName().trim());
        }
        if (dto.isEmailPresent()) {
            if (dto.getEmail() == null || dto.getEmail().isBlank()) {
                throw new BadRequestException("Email cannot be null or blank");
            }
            existing.setEmail(dto.getEmail().trim());
        }
        if (dto.isPhoneNumberPresent()) {
            if (dto.getPhoneNumber() == null || dto.getPhoneNumber().isBlank()) {
                throw new BadRequestException("Phone number cannot be null or blank");
            }
            existing.setPhoneNum(dto.getPhoneNumber().trim());
        }
        if (dto.isBioPresent()) {
            if (dto.getBio() == null || dto.getBio().isBlank()) {
                throw new BadRequestException("Bio cannot be null or blank");
            }
            existing.setBio(dto.getBio().trim());
        }
        if (dto.isGithubUrlPresent()) {
            existing.setGithubInURL(trimToNull(dto.getGithubUrl()));
        }
        if (dto.isLinkedInUrlPresent()) {
            existing.setLinkedInURL(trimToNull(dto.getLinkedInUrl()));
        }
        if (dto.isYearsOfExperiencePresent()) {
            existing.setYearsOfExperience(dto.getYearsOfExperience());
        }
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

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
