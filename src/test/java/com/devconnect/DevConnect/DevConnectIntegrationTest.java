package com.devconnect.DevConnect;

import com.jayway.jsonpath.JsonPath;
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
    void developerCrudPutPatchAndSkillSearchFlow() throws Exception {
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
        String createResponse = mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Abhimanyu"))
                .andExpect(jsonPath("$.skills", containsInAnyOrder("Java", "Spring Boot")))
                .andReturn().getResponse().getContentAsString();

        Long devId = JsonPath.<Number>read(createResponse, "$.id").longValue();

        // Duplicate Check -> 409 Conflict
        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isConflict());

        // PATCH partial update -> untouched fields remain unchanged
        mockMvc.perform(patch("/api/v1/developers/{id}", devId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"city\":\"Pune\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Pune"))
                .andExpect(jsonPath("$.name").value("Abhimanyu"))
                .andExpect(jsonPath("$.email").value("abhimanyu@devconnect.io"));

        // PUT full update
        String putJson = """
                {
                  "name": "Abhimanyu Negi",
                  "email": "abhimanyu@devconnect.io",
                  "phoneNumber": "9876543210",
                  "bio": "Senior backend engineer",
                  "city": "Delhi",
                  "yearsOfExperience": 4.0,
                  "gitHubUrl": "abhimanyu-dev",
                  "linkedInUrl": "https://linkedin.com/in/abhimanyu",
                  "skills": ["Java", "PostgreSQL"]
                }
                """;
        mockMvc.perform(put("/api/v1/developers/{id}", devId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Abhimanyu Negi"))
                .andExpect(jsonPath("$.city").value("Delhi"));

        // Matching & non-matching skill search
        mockMvc.perform(get("/api/v1/developers/search").param("skill", "postgresql"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "Rust"))
                .andExpect(status().isNoContent());

        // Unknown ID -> 404 Not Found
        mockMvc.perform(get("/api/v1/developers/{id}", 999999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void projectCrudPutPatchSkillSearchAndDeveloperProjectsFlow() throws Exception {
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

        Long ownerId = JsonPath.<Number>read(ownerResponse, "$.id").longValue();

        String projectJson = """
                {
                  "title": "DevConnect API",
                  "description": "Open-source developer collaboration backend",
                  "ownerId": %d,
                  "skills": ["Java", "Spring Boot"]
                }
                """.formatted(ownerId);

        String projectResponse = mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(projectJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("DevConnect API"))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.memberCount").value(1))
                .andExpect(jsonPath("$.skills", containsInAnyOrder("Java", "Spring Boot")))
                .andReturn().getResponse().getContentAsString();

        Long projectId = JsonPath.<Number>read(projectResponse, "$.id").longValue();

        // PATCH project -> untouched fields remain unchanged
        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.title").value("DevConnect API"));

        // PUT project full update
        mockMvc.perform(put("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "DevConnect Platform",
                                  "description": "Updated description",
                                  "status": "COMPLETED",
                                  "skills": ["Spring Boot", "PostgreSQL"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("DevConnect Platform"))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        // Skill search on projects
        mockMvc.perform(get("/api/v1/projects/search").param("skill", "PostgreSQL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "Go"))
                .andExpect(status().isNoContent());

        // Projects by developer ID (both routes)
        mockMvc.perform(get("/api/v1/developers/{id}/projects", ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/v1/projects/developer/{developerId}", ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Members list
        mockMvc.perform(get("/api/v1/projects/{id}/members", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].role").value("OWNER"));
    }
}
