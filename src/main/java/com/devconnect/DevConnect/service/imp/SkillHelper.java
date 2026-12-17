package com.devconnect.DevConnect.service.imp;

import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class SkillHelper {

    private final SkillRepository skillRepository;

    public SkillHelper(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<Skill> resolveSkills(List<Long> skillIds, List<String> skillNames) {
        Map<Long, Skill> resolvedById = new LinkedHashMap<>();

        if (skillIds != null && !skillIds.isEmpty()) {
            Set<Long> uniqueIds = new LinkedHashSet<>();
            for (Long id : skillIds) {
                if (id == null) {
                    throw new BadRequestException("Skill ID cannot be null");
                }
                uniqueIds.add(id);
            }

            List<Skill> foundSkills = skillRepository.findAllById(uniqueIds);
            Map<Long, Skill> foundById = new LinkedHashMap<>();
            for (Skill skill : foundSkills) {
                foundById.put(skill.getId(), skill);
            }

            for (Long requestedId : uniqueIds) {
                Skill found = foundById.get(requestedId);
                if (found == null) {
                    throw new ResourceNotFoundException("Skill not found with id: " + requestedId);
                }
                resolvedById.put(found.getId(), found);
            }
        }

        if (skillNames != null && !skillNames.isEmpty()) {
            Set<String> seenLower = new LinkedHashSet<>();
            for (String rawName : skillNames) {
                if (rawName == null || rawName.isBlank()) {
                    continue;
                }
                String trimmed = rawName.trim();
                String lower = trimmed.toLowerCase(Locale.ROOT);
                if (!seenLower.add(lower)) {
                    continue;
                }
                Skill skill = skillRepository
                    .findByNameIgnoreCase(trimmed)
                    .orElseGet(() -> skillRepository.save(new Skill(trimmed, "General")));
                resolvedById.put(skill.getId(), skill);
            }
        }

        return new ArrayList<>(resolvedById.values());
    }
}
