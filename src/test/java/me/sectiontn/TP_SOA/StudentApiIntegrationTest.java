package me.sectiontn.TP_SOA;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

import me.sectiontn.TP_SOA.repository.StudentRepository;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Parcours complet login + CRUD sur la vraie couche JPA (base H2 en mémoire à la place de PostgreSQL).
 */
@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase
class StudentApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private StudentRepository repository;

    @BeforeEach
    void emptyTable() {
        repository.deleteAll();
    }

    @Test
    void fullCrudFlowWithJwt() throws Exception {
        String bearer = "Bearer " + login();

        String created = mvc.perform(post("/api/students")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Mohamed\",\"level\":\"L5\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = ((Number) JsonPath.read(created, "$.id")).longValue();

        mvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nom").value("Mohamed"));

        mvc.perform(put("/api/students/" + id)
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Mohamed Ali\",\"level\":\"M2\"}"))
                .andExpect(status().isOk());
        assertEquals("Mohamed Ali", repository.findById(id).orElseThrow().getNom());

        mvc.perform(delete("/api/students/" + id).header("Authorization", bearer))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/students/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Étudiant introuvable"));
    }

    @Test
    void writeWithoutTokenLeavesTheTableUntouched() throws Exception {
        mvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Intrus\",\"level\":\"L1\"}"))
                .andExpect(status().isUnauthorized());

        assertEquals(0, repository.count());
    }

    private String login() throws Exception {
        String body = mvc.perform(post("/api/auth/login").with(request -> {
                    request.addHeader("Authorization", "Basic UmF5ZW46UmF5ZW4xMjM0");
                    return request;
                }))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }
}
