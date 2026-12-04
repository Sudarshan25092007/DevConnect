package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Project;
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
            if (project.getSkills() != null) {
                for (String projectSkill : project.getSkills()) {
                    if (projectSkill != null && projectSkill.equalsIgnoreCase(skill)) {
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
            boolean isOwner = Objects.equals(project.getOwnerId(), id);
            boolean isMember = project.getMembers() != null && project.getMembers().contains(id);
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
        for (Project existing : projectStore.values()) {
            boolean sameTitle = project.getProjectTitle() != null
                    && project.getProjectTitle().equalsIgnoreCase(existing.getProjectTitle());
            boolean sameOwner = Objects.equals(project.getOwnerId(), existing.getOwnerId());
            if (sameTitle && sameOwner) {
                return null;
            }
        }
        project.setProjectId(counter.getAndIncrement());
        if (project.getCreatedAt() == null) {
            project.setCreatedAt(LocalDateTime.now());
        }
        if (project.getSkills() == null) {
            project.setSkills(new ArrayList<>());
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
        if (project.getSkills() == null) {
            project.setSkills(new ArrayList<>());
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
                existing.setOwnerId(number.longValue());
            } else if (val == null) {
                existing.setOwnerId(null);
            }
        }
        if (updatedValues.containsKey("skills")) {
            Object val = updatedValues.get("skills");
            if (val instanceof List<?> list) {
                List<String> updatedSkills = new ArrayList<>();
                for (Object item : list) {
                    if (item != null) {
                        updatedSkills.add(item.toString());
                    }
                }
                existing.setSkills(updatedSkills);
            }
        }
        if (updatedValues.containsKey("members")) {
            Object val = updatedValues.get("members");
            if (val instanceof List<?> list) {
                List<Long> updatedMembers = new ArrayList<>();
                for (Object item : list) {
                    if (item instanceof Number number) {
                        updatedMembers.add(number.longValue());
                    }
                }
                existing.setMembers(updatedMembers);
            }
        }

        return existing;
    }
}
