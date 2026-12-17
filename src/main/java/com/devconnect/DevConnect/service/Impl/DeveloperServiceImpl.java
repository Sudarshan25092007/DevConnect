package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
        return DeveloperResponseDTO.from(developer);
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return developerRepository.getDeveloperBySkill(skill.trim()).stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        String email = dto.getEmail() != null ? dto.getEmail().trim() : null;
        String phone = dto.getPhoneNumber() != null ? dto.getPhoneNumber().trim() : null;

        if (hasDuplicateContact(email, phone, null)) {
            return null;
        }

        Developer developer = new Developer();
        developer.setName(dto.getName().trim());
        developer.setEmail(email);
        developer.setPhoneNumber(phone);
        developer.setBio(dto.getBio().trim());
        developer.setGitHubURL(dto.getGithubUrl());
        developer.setLinkedInURL(dto.getLinkedInUrl());
        developer.setYearsOfExperience(dto.getYearsOfExperience());
        developer.setSkills(skillResolver.resolveSkills(dto.getSkills()));

        Developer savedDeveloper = developerRepository.save(developer);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, UpdateDeveloperRequestDTO dto) {
        Developer existing = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));

        String email = dto.getEmail().trim();
        String phone = dto.getPhoneNumber().trim();

        if (hasDuplicateContact(email, phone, developerId)) {
            return null;
        }

        existing.setName(dto.getName().trim());
        existing.setEmail(email);
        existing.setPhoneNumber(phone);
        existing.setBio(dto.getBio().trim());
        existing.setGitHubURL(dto.getGithubUrl());
        existing.setLinkedInURL(dto.getLinkedInUrl());
        existing.setYearsOfExperience(dto.getYearsOfExperience());
        existing.setSkills(dto.getSkills() != null
                ? skillResolver.resolveSkills(dto.getSkills())
                : new ArrayList<>());

        Developer saved = developerRepository.save(existing);
        return DeveloperResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO patchDeveloper(Long developerId, PatchDeveloperRequestDTO dto) {
        Developer existing = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));

        if (dto == null) {
            return DeveloperResponseDTO.from(existing);
        }

        String nextEmail = dto.getEmail() != null ? dto.getEmail().trim() : null;
        String nextPhone = dto.getPhoneNumber() != null ? dto.getPhoneNumber().trim() : null;

        if ((nextEmail != null && developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(nextEmail, developerId))
                || (nextPhone != null && developerRepository.existsByPhoneNumberAndDeveloperIdNot(nextPhone, developerId))) {
            return null;
        }

        if (dto.getName() != null && !dto.getName().isBlank()) {
            existing.setName(dto.getName().trim());
        }
        if (nextEmail != null && !nextEmail.isBlank()) {
            existing.setEmail(nextEmail);
        }
        if (nextPhone != null && !nextPhone.isBlank()) {
            existing.setPhoneNumber(nextPhone);
        }
        if (dto.getBio() != null && !dto.getBio().isBlank()) {
            existing.setBio(dto.getBio().trim());
        }
        if (dto.getGithubUrl() != null) {
            existing.setGitHubURL(dto.getGithubUrl());
        }
        if (dto.getLinkedInUrl() != null) {
            existing.setLinkedInURL(dto.getLinkedInUrl());
        }
        if (dto.getYearsOfExperience() != null) {
            existing.setYearsOfExperience(dto.getYearsOfExperience());
        }
        if (dto.getSkills() != null) {
            existing.setSkills(skillResolver.resolveSkills(dto.getSkills()));
        }

        Developer saved = developerRepository.save(existing);
        return DeveloperResponseDTO.from(saved);
    }

    private boolean hasDuplicateContact(String email, String phone, Long excludeDeveloperId) {
        if (excludeDeveloperId == null) {
            boolean emailExists = email != null && developerRepository.findByEmailIgnoreCase(email).isPresent();
            boolean phoneExists = phone != null && developerRepository.findByPhoneNumber(phone).isPresent();
            return emailExists || phoneExists;
        }
        boolean emailExists = email != null
                && developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, excludeDeveloperId);
        boolean phoneExists = phone != null
                && developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, excludeDeveloperId);
        return emailExists || phoneExists;
    }
}
