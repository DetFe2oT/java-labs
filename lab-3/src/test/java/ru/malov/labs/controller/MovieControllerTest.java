package ru.malov.labs.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
@Transactional
class MovieControllerTest {

    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");

    private static final String MOVIE_JSON = """
            {"title":"Анна","rating":42.5}
            """;

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createdMovieCanBeReadUpdatedAndDeleted() throws Exception {
        int id = createMovie();
        assertTrue(id > 0);

        mockMvc.perform(get("/movies/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value("Анна"))
                .andExpect(jsonPath("$.rating").value(42.5));

        mockMvc.perform(put("/movies/{id}", id).contentType(APPLICATION_JSON).content("""
                        {"title":"Ирина","rating":80.75}
                        """))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/movies").param("title", "Ирина"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.rating").value(80.75));

        mockMvc.perform(delete("/movies/{id}", id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/movies/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void listUsesIdMovieAndNameSearchReturnsFirstMatchingMovie() throws Exception {
        int firstId = createMovie();
        int secondId = createMovie();

        mockMvc.perform(get("/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(firstId))
                .andExpect(jsonPath("$[1].id").value(secondId));
        mockMvc.perform(get("/movies").param("title", "Анна"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(firstId));
    }

    @Test
    void emptyDatabaseReturnsEmptyList() throws Exception {
        mockMvc.perform(get("/movies")).andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test
    void missingMoviesReturnNotFound() throws Exception {
        mockMvc.perform(get("/movies/0")).andExpect(status().isNotFound());
        mockMvc.perform(get("/movies").param("title", "Анна")).andExpect(status().isNotFound());
        mockMvc.perform(put("/movies/0").contentType(APPLICATION_JSON).content(MOVIE_JSON))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/movies/0")).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"title\":\"  \",\"rating\":15}",
            "{\"rating\":15}",
            "{\"title\":\"Анна\"}"
    })
    void invalidMovieIsRejected(String json) throws Exception {
        mockMvc.perform(post("/movies").contentType(APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/movies/1").contentType(APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    private int createMovie() throws Exception {
        String body = mockMvc.perform(post("/movies").contentType(APPLICATION_JSON).content(MOVIE_JSON))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return Integer.parseInt(body);
    }
}
