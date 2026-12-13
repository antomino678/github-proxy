package com.antomino678.github_proxy.controller;

import com.antomino678.github_proxy.dto.RepositoryInfoDto;
import com.antomino678.github_proxy.exception.RepositoryNotFoundException;
import com.antomino678.github_proxy.service.LocalRepositoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class LocalRepositoryControllerTest {
    @MockitoBean
    private LocalRepositoryService localRepositoryService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getRepository_RepositorySaved_RepositoryReturned() throws Exception {
        // given
        when(localRepositoryService.getRepository("antomino678", "medicalclinic"))
                .thenReturn(new RepositoryInfoDto("antomino678/medicalclinic",
                        "Medical clinic API",
                        "https://github.com/antomino678/medicalclinic",
                        50L,
                        Instant.parse("2025-01-15T10:30:00Z")));

        // when and then
        mockMvc.perform(get("/local/repositories/antomino678/medicalclinic"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("antomino678/medicalclinic"))
                .andExpect(jsonPath("$.description").value("Medical clinic API"))
                .andExpect(jsonPath("$.cloneUrl").value("https://github.com/antomino678/medicalclinic"))
                .andExpect(jsonPath("$.stars").value(50))
                .andExpect(jsonPath("$.createdAt").value("2025-01-15T10:30:00Z"));
    }

    @Test
    void getRepository_RepositoryNotSaved_NotFoundReturned() throws Exception {
        // given
        when(localRepositoryService.getRepository("antomino678", "medicalclinic"))
                .thenThrow(new RepositoryNotFoundException("antomino678", "medicalclinic"));

        // when and then
        mockMvc.perform(get("/local/repositories/antomino678/medicalclinic"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Repository owned by: antomino678, named: medicalclinic not found in local database"));
    }
}
