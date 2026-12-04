package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Project;

import java.util.List;
import java.util.Map;

public interface ProjectService {

    List<Project> getAllProjects();

    Project getProjectById(Long id);

    List<Project> getProjectsBySkill(String skill);

    List<Project> getProjectsByDeveloperId(Long id);

    Project createProject(Project project);

    Project replaceProject(Long id, Project project);

    Project updateProject(Long id, Map<String, Object> updatedValues);
}
