package com.devconnect.DevConnect.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class DeveloperControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthAndStatusEndpointsReturnOk() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("DevConnect Application is LIVE and HEALTHY!!!"));

        mockMvc.perform(get("/api/v1/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Status").value("Live and Healthy"));
    }

    @Test
    void fullDeveloperLifecycleCreateGetListUpdatePatchSearchAndConflicts() throws Exception {
        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isNotFound());

        String createFirst = """
                {
                  "name": "Darshan Patil",
                  "email": "darshan@example.com",
                  "phoneNumber": "+919876543210",
                  "bio": "Full Stack Developer",
                  "linkedInUrl": "https://linkedin.com/in/darshan",
                  "githubUrl": "https://github.com/Sudarshan25092007",
                  "yearsOfExperience": 2.5,
                  "skills": ["Java", "Spring Boot", "PostgreSQL"]
                }
                """;

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createFirst))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Darshan Patil"))
                .andExpect(jsonPath("$.githubUrl").value("https://github.com/Sudarshan25092007"))
                .andExpect(jsonPath("$.yearsOfExperience").value(2.5))
                .andExpect(jsonPath("$.skills.length()").value(3))
                .andExpect(jsonPath("$.skills[0]").value("Java"));

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createFirst))
                .andExpect(status().isConflict());

        String createSecond = """
                {
                  "name": "Alex Chen",
                  "email": "alex@example.com",
                  "phoneNumber": "+14155550101",
                  "bio": "Backend Engineer",
                  "yearsOfExperience": 4.0,
                  "skills": ["Go", "Docker"]
                }
                """;

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createSecond))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2));

        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(get("/api/v1/developers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("darshan@example.com"));

        mockMvc.perform(get("/api/v1/developers/999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "postgresql"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Darshan Patil"));

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "rust"))
                .andExpect(status().isNotFound());

        String putJson = """
                {
                  "name": "Darshan H J",
                  "email": "darshan.updated@example.com",
                  "phoneNumber": "+919876543210",
                  "bio": "Senior Java Developer",
                  "githubUrl": "https://github.com/Sudarshan25092007",
                  "yearsOfExperience": 3.0,
                  "skills": ["Java", "Kubernetes"]
                }
                """;

        mockMvc.perform(put("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Darshan H J"))
                .andExpect(jsonPath("$.email").value("darshan.updated@example.com"))
                .andExpect(jsonPath("$.linkedinUrl").doesNotExist())
                .andExpect(jsonPath("$.skills.length()").value(2));

        String patchJson = """
                {
                  "bio": "Staff Backend Engineer",
                  "name": null
                }
                """;

        mockMvc.perform(patch("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Darshan H J"))
                .andExpect(jsonPath("$.bio").value("Staff Backend Engineer"))
                .andExpect(jsonPath("$.yearsOfExperience").value(3.0));

        String conflictPatchJson = """
                {
                  "email": "alex@example.com"
                }
                """;

        mockMvc.perform(patch("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(conflictPatchJson))
                .andExpect(status().isConflict());
    }
}
