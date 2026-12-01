package com.devconnect.DevConnect.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Project {
    private Long id;
    private String title;
    private String description;
    private List<String> skills;
    private String gitHubURL;
    private String liveURL;
    private String status;
    private Long developerId;
    private LocalDateTime createdAt;

    public Project() {
        this.createdAt = LocalDateTime.now();
        this.skills = new ArrayList<>();
    }

    public Project(String title, String description, List<String> skills, String gitHubURL, String liveURL, String status, Long developerId) {
        this.title = title;
        this.description = description;
        this.skills = skills != null ? new ArrayList<>(skills) : new ArrayList<>();
        this.gitHubURL = gitHubURL;
        this.liveURL = liveURL;
        this.status = status;
        this.developerId = developerId;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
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

    public void addSkill(String skill) {
        if (this.skills == null) {
            this.skills = new ArrayList<>();
        }
        if (skill != null && !skill.isBlank()) {
            this.skills.add(skill);
        }
    }

    public void addSkills(List<String> skills) {
        if (skills == null) {
            return;
        }
        if (this.skills == null) {
            this.skills = new ArrayList<>();
        }
        this.skills.addAll(skills);
    }

    public String getGitHubURL() {
        return gitHubURL;
    }

    public void setGitHubURL(String gitHubURL) {
        this.gitHubURL = gitHubURL;
    }

    public String getLiveURL() {
        return liveURL;
    }

    public void setLiveURL(String liveURL) {
        this.liveURL = liveURL;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
