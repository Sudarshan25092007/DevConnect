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
    void createGetSearchAndDuplicateCheckForDevelopers() throws Exception {
        String developerJson = """
                {
                  "name": "Darshan Patil",
                  "email": "darshan@example.com",
                  "phoneNumber": "9876543210",
                  "bio": "Full Stack Developer",
                  "skills": ["Java", "Spring Boot", "PostgreSQL"],
                  "linkedInURL": "https://linkedin.com/in/darshan",
                  "gitHubURL": "https://github.com/Sudarshan25092007"
                }
                """;

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(developerJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.developerId").value(1))
                .andExpect(jsonPath("$.name").value("Darshan Patil"))
                .andExpect(jsonPath("$.skills[2]").value("PostgreSQL"))
                .andExpect(jsonPath("$.gitHubURL").value("https://github.com/Sudarshan25092007"));

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(developerJson))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/v1/developers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("darshan@example.com"));

        mockMvc.perform(get("/api/v1/developers/999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "postgresql"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Darshan Patil"));
    }
}
