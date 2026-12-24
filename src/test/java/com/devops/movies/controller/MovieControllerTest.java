package com.devops.movies.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.devops.movies.service.MovieService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class MovieControllerTest {

    private MockMvc mockMvc;

    // MockMvc праща заявки към controller-а, без да пуска истински сървър
    @BeforeEach
    void setUp() {
        MovieController controller = new MovieController(new MovieService());
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void getAllReturns200AndMovies() throws Exception {
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Inception"));
    }

    @Test
    void getUnwatchedReturnsOnlyUnwatchedMovies() throws Exception {
        mockMvc.perform(put("/api/movies/1/watched"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/movies/unwatched"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("The Matrix"));
    }

    @Test
    void getByIdReturns200AndMovie() throws Exception {
        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Inception"))
                .andExpect(jsonPath("$.year").value(2010))
                .andExpect(jsonPath("$.watched").value(false));
    }

    @Test
    void getByIdReturns404WhenMovieDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/movies/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createReturns201AndNewMovie() throws Exception {
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"Interstellar\", \"year\": 2014}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.title").value("Interstellar"))
                .andExpect(jsonPath("$.year").value(2014))
                .andExpect(jsonPath("$.watched").value(false));
    }

    @Test
    void createReturns400WhenTitleIsBlank() throws Exception {
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \" \", \"year\": 2014}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createReturns400WhenTitleIsMissing() throws Exception {
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"year\": 2014}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void markAsWatchedReturns200AndWatchedMovie() throws Exception {
        mockMvc.perform(put("/api/movies/1/watched"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.watched").value(true));
    }

    @Test
    void markAsWatchedReturns404WhenMovieDoesNotExist() throws Exception {
        mockMvc.perform(put("/api/movies/99/watched"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReturns204AndRemovesMovie() throws Exception {
        mockMvc.perform(delete("/api/movies/1"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReturns404WhenMovieDoesNotExist() throws Exception {
        mockMvc.perform(delete("/api/movies/99"))
                .andExpect(status().isNotFound());
    }
}

