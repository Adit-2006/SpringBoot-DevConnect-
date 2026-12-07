package com.devconnect.DevConnect.service.imp;

import com.devconnect.DevConnect.model.Developer;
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
    public List<Developer> getDevelopersBySkill(String skill) {

        List<Developer> developersWithSkill = new ArrayList<>();

        for(Developer developer : developerStore.values()) {
            if(developer.getSkills() != null && developer.getSkills().contains(skill)) {
                developersWithSkill.add(developer);
            }
        }
        return developersWithSkill;

    }

    @Override
    public Developer createDeveloper(Developer newDeveloper) {
        
        
        newDeveloper.setId(counter.getAndIncrement());
        if(newDeveloper.getId() > 3) {
            newDeveloper.addSkill("React");
            newDeveloper.addSkill("Java");
        }
        newDeveloper.addSkill("JavaScript");
        newDeveloper.addSkill("Python");
        newDeveloper.addSkill("Numpy");
        developerStore.put(newDeveloper.getId(), newDeveloper);


        return newDeveloper;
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