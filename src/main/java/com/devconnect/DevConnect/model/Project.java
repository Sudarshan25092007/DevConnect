package com.devconnect.DevConnect.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Project {

    private Long projectId;
    private String projectTitle;
    private String description;
    private List<String> skills;
    private Long ownerId;
    private String githubUrl;
    private List<Long> members;
    private LocalDateTime createdAt;

    public Project() {
        this.createdAt = LocalDateTime.now();
        this.skills = new ArrayList<>();
        this.members = new ArrayList<>();
    }

    public Project(String projectTitle, String description, List<String> skills, Long ownerId, String githubUrl, List<Long> members) {
        this.projectTitle = projectTitle;
        this.description = description;
        this.skills = skills != null ? new ArrayList<>(skills) : new ArrayList<>();
        this.ownerId = ownerId;
        this.githubUrl = githubUrl;
        this.members = members != null ? new ArrayList<>(members) : new ArrayList<>();
        this.createdAt = LocalDateTime.now();
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills != null ? new ArrayList<>(skills) : new ArrayList<>();
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<Long> getMembers() {
        return members;
    }

    public void setMembers(List<Long> members) {
        this.members = members != null ? new ArrayList<>(members) : new ArrayList<>();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
