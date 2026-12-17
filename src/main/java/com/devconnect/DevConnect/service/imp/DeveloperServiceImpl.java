package com.devconnect.DevConnect.service.imp;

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
import com.devconnect.DevConnect.service.DeveloperService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final DeveloperMapper developerMapper;
    private final SkillHelper skillHelper;

    public DeveloperServiceImpl(
        DeveloperRepository developerRepository,
        DeveloperMapper developerMapper,
        SkillHelper skillHelper
    ) {
        this.developerRepository = developerRepository;
        this.developerMapper = developerMapper;
        this.skillHelper = skillHelper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerMapper.toResponseDTOList(developerRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = findDeveloperOrThrow(developerId);
        return developerMapper.toResponseDTO(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Skill query parameter must not be blank");
        }
        List<Developer> developers = developerRepository.findDistinctBySkillName(skill.trim());
        return developerMapper.toResponseDTOList(developers);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(
        CreateDeveloperRequestDTO createDeveloperRequestDTO
    ) {
        if (createDeveloperRequestDTO == null) {
            throw new BadRequestException("Request body must not be null");
        }
        validateRequiredFields(
            createDeveloperRequestDTO.getName(),
            createDeveloperRequestDTO.getEmail(),
            createDeveloperRequestDTO.getPhoneNumber(),
            createDeveloperRequestDTO.getBio()
        );

        String email = createDeveloperRequestDTO.getEmail().trim();
        String phone = createDeveloperRequestDTO.getPhoneNumber().trim();

        if (developerRepository.existsByEmailIgnoreCaseOrPhoneNum(email, phone)) {
            throw new ConflictException(
                "A developer with this email or phone number already exists"
            );
        }

        List<Skill> resolvedSkills = skillHelper.resolveSkills(
            createDeveloperRequestDTO.getSkillIds(),
            createDeveloperRequestDTO.getSkills()
        );

        Developer newDeveloper = developerMapper.toEntity(
            createDeveloperRequestDTO,
            resolvedSkills
        );
        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return developerMapper.toResponseDTO(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(
        Long developerId,
        UpdateDeveloperRequestDTO updateDeveloperRequestDTO
    ) {
        if (updateDeveloperRequestDTO == null) {
            throw new BadRequestException("Request body must not be null");
        }
        Developer existing = findDeveloperOrThrow(developerId);

        validateRequiredFields(
            updateDeveloperRequestDTO.getName(),
            updateDeveloperRequestDTO.getEmail(),
            updateDeveloperRequestDTO.getPhoneNumber(),
            updateDeveloperRequestDTO.getBio()
        );

        String email = updateDeveloperRequestDTO.getEmail().trim();
        String phone = updateDeveloperRequestDTO.getPhoneNumber().trim();
        checkDuplicateEmailAndPhone(email, phone, developerId);

        List<Skill> resolvedSkills = skillHelper.resolveSkills(
            updateDeveloperRequestDTO.getSkillIds(),
            updateDeveloperRequestDTO.getSkills()
        );

        developerMapper.applyFullUpdate(existing, updateDeveloperRequestDTO, resolvedSkills);
        Developer savedDeveloper = developerRepository.save(existing);
        return developerMapper.toResponseDTO(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(
        Long developerId,
        PatchDeveloperRequestDTO patchDeveloperRequestDTO
    ) {
        if (patchDeveloperRequestDTO == null) {
            throw new BadRequestException("Request body must not be null");
        }
        Developer existing = findDeveloperOrThrow(developerId);

        developerMapper.applyPartialUpdate(existing, patchDeveloperRequestDTO);

        if (patchDeveloperRequestDTO.isEmailPresent()) {
            if (
                developerRepository.existsByEmailIgnoreCaseAndIdNot(
                    existing.getEmail(),
                    developerId
                )
            ) {
                throw new ConflictException(
                    "Another developer with this email already exists"
                );
            }
        }
        if (patchDeveloperRequestDTO.isPhoneNumberPresent()) {
            if (
                developerRepository.existsByPhoneNumAndIdNot(existing.getPhoneNum(), developerId)
            ) {
                throw new ConflictException(
                    "Another developer with this phone number already exists"
                );
            }
        }

        if (
            patchDeveloperRequestDTO.isSkillIdsPresent() ||
            patchDeveloperRequestDTO.isSkillsPresent()
        ) {
            List<Skill> resolvedSkills = skillHelper.resolveSkills(
                patchDeveloperRequestDTO.getSkillIds(),
                patchDeveloperRequestDTO.getSkills()
            );
            existing.setSkills(resolvedSkills);
        }

        Developer savedDeveloper = developerRepository.save(existing);
        return developerMapper.toResponseDTO(savedDeveloper);
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository
            .findById(developerId)
            .orElseThrow(() ->
                new ResourceNotFoundException("Developer not found with id: " + developerId)
            );
    }

    private void checkDuplicateEmailAndPhone(String email, String phone, Long excludeId) {
        if (developerRepository.existsByEmailIgnoreCaseAndIdNot(email, excludeId)) {
            throw new ConflictException("Another developer with this email already exists");
        }
        if (developerRepository.existsByPhoneNumAndIdNot(phone, excludeId)) {
            throw new ConflictException(
                "Another developer with this phone number already exists"
            );
        }
    }

    private void validateRequiredFields(
        String name,
        String email,
        String phoneNumber,
        String bio
    ) {
        if (name == null || name.isBlank()) {
            throw new BadRequestException("Name is required and must not be blank");
        }
        if (email == null || email.isBlank()) {
            throw new BadRequestException("Email is required and must not be blank");
        }
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new BadRequestException("Phone number is required and must not be blank");
        }
        if (bio == null || bio.isBlank()) {
            throw new BadRequestException("Bio is required and must not be blank");
        }
    }
}
