package com.devconnect.DevConnect.service.imp;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    // ─── In-Memory Storage ────────────────────────────────────────
    // ConcurrentHashMap is thread-safe — safe for concurrent requests
    // AtomicLong is thread-safe for ID generation
    // WARNING: All data is lost when the server restarts!
    private final Map<Long, Developer> developerStore = new ConcurrentHashMap<>();
    private final AtomicLong counter = new AtomicLong(1);
    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl (DeveloperRepository developerRepository){
        this.developerRepository = developerRepository;
    }

    @Override
    public List<Developer> getAllDevelopers() {
        return developerRepository.findAll();
    }

    @Override
    public Optional<Developer> getDeveloperById(Long developerId) {
        return developerRepository.findById(developerId);
    }

    @Override
    public List<Developer> getDevelopersBySkill(Skill techStack) {
        return  developerRepository.getDeveloperBySkill(techStack);
    }

    @Override
    public DeveloperResponse createDeveloper(
                CreateDeveloperRequestDTO createDeveloperRequestDTO) {
            
                if(developerRepository.existsByEmailOrPhoneNumber(createDeveloperRequestDTO.getEmail(),
                    createDeveloperRequestDTO.getPhoneNumber()) {
                    return null;
                }
                
    
            return developerRepository.save(newDeveloper);
        }

    @Override
    public Developer getDeveloperByEmail(String email) {
        if (email == null) {
            return null;
        }
        for (Developer developer : developerStore.values()) {
            if (email.equalsIgnoreCase(developer.getEmail())) {
                return developer;
            }
        }
        return null;
    }

    @Override
    public Developer getDeveloperByPhone(String phoneNo) {
        if (phoneNo == null) {
            return null;
        }
        for (Developer developer : developerStore.values()) {
            if (phoneNo.equals(developer.getPhoneNum())) {
                return developer;
            }
        }
        return null;
    }

}