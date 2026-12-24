package com.devops.movies.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.devops.movies.controller.VersionController;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class VersionControllerTest {

    @Test
    void versionReturns200AndCurrentVersion() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new VersionController("1.2.3")).build();

        mockMvc.perform(get("/api/version"))
                .andExpect(status().isOk())
                .andExpect(content().string("1.2.3"));
    }
}
