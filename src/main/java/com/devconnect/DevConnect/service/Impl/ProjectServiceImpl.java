package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final Map<Long, Project> projectStore = new ConcurrentHashMap<>();
    private final AtomicLong counter = new AtomicLong(1);

    @Override
    public List<Project> getAllProjects() {
        return new ArrayList<>(projectStore.values());
    }

    @Override
    public Project getProjectById(Long id) {
        if (id == null) {
            return null;
        }
        return projectStore.get(id);
    }

    @Override
    public List<Project> getProjectsBySkill(String skill) {
        List<Project> matchingProjects = new ArrayList<>();
        if (skill == null || skill.isBlank()) {
            return matchingProjects;
        }
        for (Project project : projectStore.values()) {
            if (project.getTechStack() != null) {
                for (Skill projectSkill : project.getTechStack()) {
                    if (projectSkill != null && projectSkill.getName() != null
                            && projectSkill.getName().equalsIgnoreCase(skill)) {
                        matchingProjects.add(project);
                        break;
                    }
                }
            }
        }
        return matchingProjects;
    }

    @Override
    public List<Project> getProjectsByDeveloperId(Long id) {
        List<Project> developerProjects = new ArrayList<>();
        if (id == null) {
            return developerProjects;
        }
        for (Project project : projectStore.values()) {
            Long ownerId = project.getOwner() != null ? project.getOwner().getDeveloperId() : null;
            boolean isOwner = Objects.equals(ownerId, id);
            boolean isMember = false;
            if (project.getMembers() != null) {
                for (ProjectMember member : project.getMembers()) {
                    if (member != null && member.getDeveloper() != null
                            && Objects.equals(member.getDeveloper().getDeveloperId(), id)) {
                        isMember = true;
                        break;
                    }
                }
            }
            if (isOwner || isMember) {
                developerProjects.add(project);
            }
        }
        return developerProjects;
    }

    @Override
    public Project createProject(Project project) {
        if (project == null) {
            return null;
        }
        Long incomingOwnerId = project.getOwner() != null ? project.getOwner().getDeveloperId() : null;
        for (Project existing : projectStore.values()) {
            boolean sameTitle = project.getProjectTitle() != null
                    && project.getProjectTitle().equalsIgnoreCase(existing.getProjectTitle());
            Long existingOwnerId = existing.getOwner() != null ? existing.getOwner().getDeveloperId() : null;
            boolean sameOwner = Objects.equals(incomingOwnerId, existingOwnerId);
            if (sameTitle && sameOwner) {
                return null;
            }
        }
        project.setProjectId(counter.getAndIncrement());
        if (project.getCreatedAt() == null) {
            project.setCreatedAt(LocalDateTime.now());
        }
        if (project.getTechStack() == null) {
            project.setTechStack(new ArrayList<>());
        }
        if (project.getMembers() == null) {
            project.setMembers(new ArrayList<>());
        }
        projectStore.put(project.getProjectId(), project);
        return project;
    }

    @Override
    public Project replaceProject(Long id, Project project) {
        if (id == null || project == null || !projectStore.containsKey(id)) {
            return null;
        }
        Project existing = projectStore.get(id);
        project.setProjectId(id);
        if (project.getCreatedAt() == null) {
            project.setCreatedAt(existing.getCreatedAt() != null ? existing.getCreatedAt() : LocalDateTime.now());
        }
        if (project.getTechStack() == null) {
            project.setTechStack(new ArrayList<>());
        }
        if (project.getMembers() == null) {
            project.setMembers(new ArrayList<>());
        }
        projectStore.put(id, project);
        return project;
    }

    @Override
    public Project updateProject(Long id, Map<String, Object> updatedValues) {
        if (id == null || updatedValues == null) {
            return null;
        }
        Project existing = projectStore.get(id);
        if (existing == null) {
            return null;
        }

        if (updatedValues.containsKey("projectTitle")) {
            Object val = updatedValues.get("projectTitle");
            existing.setProjectTitle(val != null ? val.toString() : null);
        }
        if (updatedValues.containsKey("description")) {
            Object val = updatedValues.get("description");
            existing.setDescription(val != null ? val.toString() : null);
        }
        if (updatedValues.containsKey("githubUrl")) {
            Object val = updatedValues.get("githubUrl");
            existing.setGithubUrl(val != null ? val.toString() : null);
        }
        if (updatedValues.containsKey("ownerId")) {
            Object val = updatedValues.get("ownerId");
            if (val instanceof Number number) {
                Developer owner = new Developer();
                owner.setDeveloperId(number.longValue());
                existing.setOwner(owner);
            } else if (val == null) {
                existing.setOwner(null);
            }
        }

        return existing;
    }
}
