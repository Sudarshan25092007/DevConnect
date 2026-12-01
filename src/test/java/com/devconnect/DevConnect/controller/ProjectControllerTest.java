package com.devconnect.DevConnect.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createAndGetAllProjects() throws Exception {
        String projectJson = """
                {
                  "title": "DevConnect API",
                  "description": "Backend service for developers",
                  "skills": ["Java", "Spring Boot"],
                  "gitHubURL": "https://github.com/example/devconnect",
                  "liveURL": "https://devconnect.example.com",
                  "status": "IN_PROGRESS",
                  "developerId": 1
                }
                """;

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(projectJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("DevConnect API"))
                .andExpect(jsonPath("$.skills[0]").value("Java"));

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("DevConnect API"));
    }

    @Test
    void getProjectsBySkillFiltersMatchingProjects() throws Exception {
        String javaProject = """
                {
                  "title": "Spring Microservice",
                  "description": "Java microservice",
                  "skills": ["Java", "Docker"],
                  "status": "OPEN",
                  "developerId": 1
                }
                """;
        String reactProject = """
                {
                  "title": "Portfolio UI",
                  "description": "React frontend",
                  "skills": ["React", "TypeScript"],
                  "status": "OPEN",
                  "developerId": 2
                }
                """;

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(javaProject))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reactProject))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Spring Microservice"));
    }
}
