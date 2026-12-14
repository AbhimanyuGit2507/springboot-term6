package com.devconnect.DevConnect;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DevConnectIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthEndpointReturnsLiveMessage() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("DevConnect backend is LIVE")));
    }

    @Test
    void developerCrudAndSearchFlow() throws Exception {
        String createJson = """
                {
                  "name": "Abhimanyu",
                  "email": "abhimanyu@devconnect.io",
                  "phoneNumber": "9876543210",
                  "bio": "Backend engineer building Spring Boot microservices",
                  "city": "Bangalore",
                  "yearsOfExperience": 3.5,
                  "gitHubUrl": "abhimanyu-dev",
                  "linkedInUrl": "https://linkedin.com/in/abhimanyu",
                  "skills": ["Java", "Spring Boot"]
                }
                """;

        // Create
        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Abhimanyu"))
                .andExpect(jsonPath("$.skills", containsInAnyOrder("Java", "Spring Boot")));

        // Duplicate Check -> 409 Conflict
        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isConflict());

        // Search by skill
        mockMvc.perform(get("/api/v1/developers/search").param("skill", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email").value("abhimanyu@devconnect.io"));

        // Validation failure -> 400 Bad Request
        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"A\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").exists());
    }

    @Test
    void projectAndMembershipFlow() throws Exception {
        String ownerJson = """
                {
                  "name": "Owner Dev",
                  "email": "owner@devconnect.io",
                  "phoneNumber": "9111111111",
                  "bio": "Project owner",
                  "yearsOfExperience": 5.0
                }
                """;

        String ownerResponse = mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ownerJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Number ownerIdNum = com.jayway.jsonpath.JsonPath.read(ownerResponse, "$.id");
        Long ownerId = ownerIdNum.longValue();

        String projectJson = """
                {
                  "title": "DevConnect API",
                  "description": "Open-source developer collaboration backend",
                  "ownerId": %d
                }
                """.formatted(ownerId);

        String projectResponse = mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(projectJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("DevConnect API"))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.memberCount").value(1))
                .andReturn().getResponse().getContentAsString();

        Number projectIdNum = com.jayway.jsonpath.JsonPath.read(projectResponse, "$.id");
        Long projectId = projectIdNum.longValue();

        mockMvc.perform(patch("/api/v1/projects/{id}/status", projectId)
                        .param("status", "IN_PROGRESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(get("/api/v1/projects/{id}/members", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].role").value("OWNER"));
    }
}
