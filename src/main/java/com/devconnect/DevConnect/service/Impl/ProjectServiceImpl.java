package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final Map<Long, Project> projectStore = new ConcurrentHashMap<>();
    private final AtomicLong counter = new AtomicLong(1);

    @Override
    public Project create(Project project) {
        if (project == null) {
            return null;
        }
        project.setId(counter.getAndIncrement());
        if (project.getSkills() == null) {
            project.setSkills(new ArrayList<>());
        }
        projectStore.put(project.getId(), project);
        return project;
    }

    @Override
    public List<Project> getAllProjects() {
        return new ArrayList<>(projectStore.values());
    }

    @Override
    public List<Project> getProjectsBySkill(String skill) {
        List<Project> projectsWithSkill = new ArrayList<>();
        if (skill == null || skill.isBlank()) {
            return projectsWithSkill;
        }
        for (Project project : projectStore.values()) {
            if (project.getSkills() != null) {
                for (String projectSkill : project.getSkills()) {
                    if (projectSkill != null && projectSkill.equalsIgnoreCase(skill)) {
                        projectsWithSkill.add(project);
                        break;
                    }
                }
            }
        }
        return projectsWithSkill;
    }
}
