package io.github.pulinmori.campussphere.system.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SystemController.class)
class SystemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnApplicationStatus() throws Exception {

        mockMvc.perform(get("/api/v1/status"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.application")
                        .value("CampusSphere"))
                .andExpect(jsonPath("$.status")
                        .value("UP"))
                .andExpect(jsonPath("$.apiVersion")
                        .value("v1"));
    }

    @Test
    void shouldRejectUnsupportedPostRequest() throws Exception {

        mockMvc.perform(post("/api/v1/status"))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void shouldReturnNotFoundForUnknownEndpoint() throws Exception {

        mockMvc.perform(get("/api/v1/unknown"))
                .andExpect(status().isNotFound());
    }
}