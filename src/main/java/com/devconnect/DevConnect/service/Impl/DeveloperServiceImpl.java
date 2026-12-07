package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final Map<Long, Developer> developerStore = new ConcurrentHashMap<>();
    private final AtomicLong counter = new AtomicLong(1);

    @Override
    public List<Developer> getAllDevelopers() {
        return new ArrayList<>(developerStore.values());
    }

    @Override
    public Developer getDeveloperById(Long developerId) {
        if (developerId == null) {
            return null;
        }
        return developerStore.get(developerId);
    }

    @Override
    public List<Developer> getDevelopersBySkill(String skill) {
        List<Developer> developersWithSkill = new ArrayList<>();
        if (skill == null || skill.isBlank()) {
            return developersWithSkill;
        }
        for (Developer developer : developerStore.values()) {
            if (developer.getSkills() != null) {
                for (String devSkill : developer.getSkills()) {
                    if (devSkill != null && devSkill.equalsIgnoreCase(skill)) {
                        developersWithSkill.add(developer);
                        break;
                    }
                }
            }
        }
        return developersWithSkill;
    }

    @Override
    public Developer createDeveloper(Developer newDeveloper) {
        if (newDeveloper == null) {
            return null;
        }
        if ((newDeveloper.getEmail() != null && getDeveloperByEmail(newDeveloper.getEmail()) != null)
                || (newDeveloper.getPhoneNumber() != null && getDeveloperByPhone(newDeveloper.getPhoneNumber()) != null)) {
            return null;
        }

        newDeveloper.setDeveloperId(counter.getAndIncrement());
        if (newDeveloper.getCreatedAt() == null) {
            newDeveloper.setCreatedAt(LocalDateTime.now());
        }
        if (newDeveloper.getUpdatedAt() == null) {
            newDeveloper.setUpdatedAt(LocalDateTime.now());
        }
        if (newDeveloper.getSkills() == null) {
            newDeveloper.setSkills(new ArrayList<>());
        }
        developerStore.put(newDeveloper.getDeveloperId(), newDeveloper);
        return newDeveloper;
    }

    @Override
    public Developer getDeveloperByEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        for (Developer developer : developerStore.values()) {
            if (developer.getEmail() != null && developer.getEmail().equalsIgnoreCase(email)) {
                return developer;
            }
        }
        return null;
    }

    @Override
    public Developer getDeveloperByPhone(String phoneNo) {
        if (phoneNo == null || phoneNo.isBlank()) {
            return null;
        }
        for (Developer developer : developerStore.values()) {
            if (developer.getPhoneNumber() != null && developer.getPhoneNumber().equals(phoneNo)) {
                return developer;
            }
        }
        return null;
    }
}
