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

    private void seedTwoDevelopers() throws Exception {
        String dev1 = """
                {
                  "name": "Darshan Patil",
                  "email": "darshan@example.com",
                  "phoneNumber": "+919876543210",
                  "bio": "Full Stack Developer",
                  "yearsOfExperience": 2.0,
                  "skills": ["Java", "Spring Boot"]
                }
                """;
        String dev2 = """
                {
                  "name": "Alex Chen",
                  "email": "alex@example.com",
                  "phoneNumber": "+14155550101",
                  "bio": "Frontend Engineer",
                  "yearsOfExperience": 3.0,
                  "skills": ["React", "TypeScript"]
                }
                """;
        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dev1))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dev2))
                .andExpect(status().isCreated());
    }

    @Test
    void createGetByIdGetAllAndConflictChecks() throws Exception {
        seedTwoDevelopers();

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isNotFound());

        String projectJson = """
                {
                  "projectTitle": "DevConnect API",
                  "description": "Backend service for developers",
                  "ownerId": 1,
                  "githubUrl": "https://github.com/example/devconnect",
                  "techStack": ["Java", "Spring Boot"],
                  "members": [
                    { "developerId": 2, "role": "CONTRIBUTOR" }
                  ]
                }
                """;

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(projectJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectId").value(1))
                .andExpect(jsonPath("$.projectTitle").value("DevConnect API"))
                .andExpect(jsonPath("$.ownerId").value(1))
                .andExpect(jsonPath("$.ownerName").value("Darshan Patil"))
                .andExpect(jsonPath("$.techStack.length()").value(2))
                .andExpect(jsonPath("$.members[0].developerId").value(2))
                .andExpect(jsonPath("$.members[0].role").value("CONTRIBUTOR"));

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(projectJson))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/v1/projects/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(1));

        mockMvc.perform(get("/api/v1/projects/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchBySkillDeveloperProjectsPutAndPatch() throws Exception {
        seedTwoDevelopers();

        String javaProject = """
                {
                  "projectTitle": "Spring Microservice",
                  "description": "Java microservice",
                  "ownerId": 1,
                  "techStack": ["Java", "Docker"],
                  "members": [
                    { "developerId": 2, "role": "MENTOR" }
                  ]
                }
                """;
        String reactProject = """
                {
                  "projectTitle": "Portfolio UI",
                  "description": "React frontend",
                  "ownerId": 2,
                  "techStack": ["React", "TypeScript"]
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

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "elixir"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/projects/developers/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(get("/api/v1/projects/developers/999"))
                .andExpect(status().isNotFound());

        String putJson = """
                {
                  "projectTitle": "Spring Cloud Service",
                  "description": "Updated microservice",
                  "ownerId": 1,
                  "githubUrl": "https://github.com/example/spring-cloud",
                  "techStack": ["Java", "PostgreSQL"],
                  "members": [
                    { "developerId": 2, "role": "ADMIN" }
                  ]
                }
                """;

        mockMvc.perform(put("/api/v1/projects/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectTitle").value("Spring Cloud Service"))
                .andExpect(jsonPath("$.techStack[1]").value("PostgreSQL"))
                .andExpect(jsonPath("$.members[0].role").value("ADMIN"));

        String patchJson = """
                {
                  "description": "Patched description",
                  "projectTitle": null
                }
                """;

        mockMvc.perform(patch("/api/v1/projects/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectTitle").value("Spring Cloud Service"))
                .andExpect(jsonPath("$.description").value("Patched description"))
                .andExpect(jsonPath("$.githubUrl").value("https://github.com/example/spring-cloud"));
    }
}
