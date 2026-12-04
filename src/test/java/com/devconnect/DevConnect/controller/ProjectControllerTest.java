package com.devconnect.DevConnect.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createGetByIdAndGetAllProjects() throws Exception {
        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isNotFound());

        String projectJson = """
                {
                  "projectTitle": "DevConnect API",
                  "description": "Backend service for developers",
                  "skills": ["Java", "Spring Boot"],
                  "ownerId": 1,
                  "githubUrl": "https://github.com/example/devconnect",
                  "members": [1, 2]
                }
                """;

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(projectJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectId").value(1))
                .andExpect(jsonPath("$.projectTitle").value("DevConnect API"))
                .andExpect(jsonPath("$.skills[0]").value("Java"))
                .andExpect(jsonPath("$.ownerId").value(1))
                .andExpect(jsonPath("$.members[1]").value(2));

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].projectTitle").value("DevConnect API"));

        mockMvc.perform(get("/api/v1/projects/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(1));

        mockMvc.perform(get("/api/v1/projects/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void duplicateProjectTitleForSameOwnerReturnsConflict() throws Exception {
        String projectJson = """
                {
                  "projectTitle": "DevConnect API",
                  "description": "Backend service",
                  "skills": ["Java"],
                  "ownerId": 1
                }
                """;

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(projectJson))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(projectJson))
                .andExpect(status().isConflict());
    }

    @Test
    void searchBySkillAndDeveloperIdAndUpdateRoutes() throws Exception {
        String javaProject = """
                {
                  "projectTitle": "Spring Microservice",
                  "description": "Java microservice",
                  "skills": ["Java", "Docker"],
                  "ownerId": 1,
                  "members": [2]
                }
                """;
        String reactProject = """
                {
                  "projectTitle": "Portfolio UI",
                  "description": "React frontend",
                  "skills": ["React", "TypeScript"],
                  "ownerId": 2,
                  "members": [3]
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
                .andExpect(jsonPath("$[0].projectTitle").value("Spring Microservice"));

        mockMvc.perform(get("/api/v1/projects/developers/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        String putJson = """
                {
                  "projectTitle": "Spring Cloud Service",
                  "description": "Updated microservice",
                  "skills": ["Java", "PostgreSQL"],
                  "ownerId": 1,
                  "githubUrl": "https://github.com/example/spring-cloud",
                  "members": [1, 2, 3]
                }
                """;

        mockMvc.perform(put("/api/v1/projects/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectTitle").value("Spring Cloud Service"))
                .andExpect(jsonPath("$.skills[1]").value("PostgreSQL"));

        String patchJson = """
                {
                  "description": "Patched description"
                }
                """;

        mockMvc.perform(patch("/api/v1/projects/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectTitle").value("Spring Cloud Service"))
                .andExpect(jsonPath("$.description").value("Patched description"));
    }
}
