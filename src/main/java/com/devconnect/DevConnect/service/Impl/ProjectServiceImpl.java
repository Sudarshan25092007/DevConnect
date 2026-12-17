package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    public ProjectResponseDTO getProjectById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
        return ProjectResponseDTO.from(project);
    }

    @Override
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return projectRepository.findProjectsBySkill(skill.trim()).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id) {
        if (!developerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Developer", "id", id);
        }
        return projectRepository.findProjectsByDeveloperId(id).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        String title = dto.getProjectTitle().trim();
        Developer owner = findDeveloperOrThrow(dto.getOwnerId());

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperId(title, owner.getDeveloperId())) {
            return null;
        }

        Project project = new Project();
        project.setProjectTitle(title);
        project.setDescription(dto.getDescription().trim());
        project.setOwner(owner);
        project.setGithubUrl(dto.getGithubUrl());
        project.setTechStack(skillResolver.resolveSkills(dto.getTechStack()));

        if (dto.getMembers() != null) {
            project.addMembers(resolveMembers(dto.getMembers(), project));
        }

        Project saved = projectRepository.save(project);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO dto) {
        Project existing = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));

        String title = dto.getProjectTitle().trim();
        Developer owner = findDeveloperOrThrow(dto.getOwnerId());

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                title, owner.getDeveloperId(), id)) {
            return null;
        }

        existing.setProjectTitle(title);
        existing.setDescription(dto.getDescription().trim());
        existing.setOwner(owner);
        existing.setGithubUrl(dto.getGithubUrl());
        existing.setTechStack(dto.getTechStack() != null
                ? skillResolver.resolveSkills(dto.getTechStack())
                : new ArrayList<>());

        replaceMembers(existing, dto.getMembers() != null ? dto.getMembers() : List.of());

        Project saved = projectRepository.save(existing);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO dto) {
        Project existing = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));

        if (dto == null) {
            return ProjectResponseDTO.from(existing);
        }

        String nextTitle = dto.getProjectTitle() != null && !dto.getProjectTitle().isBlank()
                ? dto.getProjectTitle().trim()
                : existing.getProjectTitle();
        Developer nextOwner = dto.getOwnerId() != null
                ? findDeveloperOrThrow(dto.getOwnerId())
                : existing.getOwner();

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                nextTitle, nextOwner.getDeveloperId(), id)) {
            return null;
        }

        existing.setProjectTitle(nextTitle);
        existing.setOwner(nextOwner);

        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            existing.setDescription(dto.getDescription().trim());
        }
        if (dto.getGithubUrl() != null) {
            existing.setGithubUrl(dto.getGithubUrl());
        }
        if (dto.getTechStack() != null) {
            existing.setTechStack(skillResolver.resolveSkills(dto.getTechStack()));
        }
        if (dto.getMembers() != null) {
            replaceMembers(existing, dto.getMembers());
        }

        Project saved = projectRepository.save(existing);
        return ProjectResponseDTO.from(saved);
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    private void replaceMembers(Project project, List<ProjectMemberRequestDTO> memberRequests) {
        if (project.getMembers() == null) {
            project.setMembers(new ArrayList<>());
        }
        project.getMembers().clear();
        projectRepository.saveAndFlush(project);
        project.getMembers().addAll(resolveMembers(memberRequests, project));
    }

    private List<ProjectMember> resolveMembers(List<ProjectMemberRequestDTO> memberRequests, Project project) {
        Map<Long, ProjectMemberRole> uniqueMembers = new LinkedHashMap<>();
        for (ProjectMemberRequestDTO req : memberRequests) {
            if (req == null || req.getDeveloperId() == null) {
                continue;
            }
            ProjectMemberRole role = req.getRole() != null ? req.getRole() : ProjectMemberRole.CONTRIBUTOR;
            uniqueMembers.put(req.getDeveloperId(), role);
        }

        List<ProjectMember> members = new ArrayList<>(uniqueMembers.size());
        for (Map.Entry<Long, ProjectMemberRole> entry : uniqueMembers.entrySet()) {
            Developer memberDev = findDeveloperOrThrow(entry.getKey());
            members.add(new ProjectMember(memberDev, project, entry.getValue()));
        }
        return members;
    }
}
