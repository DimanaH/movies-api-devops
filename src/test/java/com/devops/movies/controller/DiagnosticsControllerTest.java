package com.devops.movies.controller;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class DiagnosticsControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new DiagnosticsController()).build();
    }

    @Test
    void pingReturns200ForAllowedHost() throws Exception {
        mockMvc.perform(get("/api/diagnostics/ping").param("host", "local"))
                .andExpect(status().isOk())
                .andExpect(content().string(startsWith("localhost -> ")));
    }

    @Test
    void pingReturns400ForInjectedCommand() throws Exception {
        mockMvc.perform(get("/api/diagnostics/ping").param("host", "local; whoami"))
                .andExpect(status().isBadRequest());
    }
}