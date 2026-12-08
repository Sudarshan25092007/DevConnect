package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    @Override
    public List<Developer> getAllDevelopers() {
        return developerRepository.findAll();
    }

    @Override
    public Optional<Developer> getDeveloperById(Long developerId) {
        if (developerId == null) {
            return Optional.empty();
        }
        return developerRepository.findById(developerId);
    }

    @Override
    public List<Developer> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return developerRepository.getDeveloperBySkill(skill);
    }

    @Override
    public Developer createDeveloper(Developer newDeveloper) {
        if (newDeveloper == null) {
            return null;
        }
        if (developerRepository.existsByEmailOrPhoneNumber(newDeveloper.getEmail(),
                newDeveloper.getPhoneNumber())) {
            return null;
        }

        newDeveloper.addSkill("React");
        newDeveloper.addSkill("Java");
        newDeveloper.addSkill("JavaScript");
        newDeveloper.addSkill("Python");
        newDeveloper.addSkill("Numpy");

        return developerRepository.save(newDeveloper);
    }
}
