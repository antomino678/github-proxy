package com.antomino678.github_proxy.controller;

import com.antomino678.github_proxy.dto.RepositoryInfoDto;
import com.antomino678.github_proxy.exception.RepositoryAlreadyExistsException;
import com.antomino678.github_proxy.service.RepositoryImportService;
import com.antomino678.github_proxy.service.RepositoryService;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class RepositoryControllerTest {
    @MockitoBean
    private RepositoryService repositoryService;

    @MockitoBean
    private RepositoryImportService repositoryImportService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getRepository_RepositoryExists_RepositoryReturned() throws Exception {
        // given
        when(repositoryService.getRepository("antomino678", "medicalclinic"))
                .thenReturn(new RepositoryInfoDto("antomino678/medicalclinic",
                        "Medical clinic API",
                        "https://github.com/antomino678/medicalclinic",
                        50L,
                        Instant.parse("2025-01-15T10:30:00Z")));

        // when and then
        mockMvc.perform(get("/repositories/antomino678/medicalclinic"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("antomino678/medicalclinic"))
                .andExpect(jsonPath("$.description").value("Medical clinic API"))
                .andExpect(jsonPath("$.cloneUrl").value("https://github.com/antomino678/medicalclinic"))
                .andExpect(jsonPath("$.stars").value(50))
                .andExpect(jsonPath("$.createdAt").value("2025-01-15T10:30:00Z"));
    }

    @Test
    void getRepository_RepositoryDoesNotExist_NotFoundReturned() throws Exception {
        // given
        when(repositoryService.getRepository("antomino678", "medicalclinic")).thenThrow(FeignException.NotFound.class);

        // when and then
        mockMvc.perform(get("/repositories/antomino678/medicalclinic"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Repository not found"));
    }

    @Test
    void getRepository_GithubUnavailable_BadGatewayReturned() throws Exception {
        // given
        when(repositoryService.getRepository("antomino678", "medicalclinic")).thenThrow(FeignException.class);

        // when and then
        mockMvc.perform(get("/repositories/antomino678/medicalclinic"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.message").value("GitHub API is unavailable"));
    }

    @Test
    void saveRepository_RepositoryExistsOnGithub_CreatedReturned() throws Exception {
        // given
        when(repositoryImportService.addRepository("antomino678", "medicalclinic"))
                .thenReturn(new RepositoryInfoDto("antomino678/medicalclinic",
                        "Medical clinic API",
                        "https://github.com/antomino678/medicalclinic",
                        50L,
                        Instant.parse("2025-01-15T10:30:00Z")));

        // when and then
        mockMvc.perform(post("/repositories/antomino678/medicalclinic"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fullName").value("antomino678/medicalclinic"))
                .andExpect(jsonPath("$.description").value("Medical clinic API"))
                .andExpect(jsonPath("$.cloneUrl").value("https://github.com/antomino678/medicalclinic"))
                .andExpect(jsonPath("$.stars").value(50))
                .andExpect(jsonPath("$.createdAt").value("2025-01-15T10:30:00Z"));
    }

    @Test
    void saveRepository_RepositoryAlreadySaved_ConflictReturned() throws Exception {
        // given
        when(repositoryImportService.addRepository("antomino678", "medicalclinic"))
                .thenThrow(new RepositoryAlreadyExistsException("antomino678", "medicalclinic"));

        // when and then
        mockMvc.perform(post("/repositories/antomino678/medicalclinic"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Repository owned by: antomino678, named: medicalclinic already exists"));
    }

    @Test
    void saveRepository_RepositoryDoesNotExistOnGithub_NotFoundReturned() throws Exception {
        // given
        when(repositoryImportService.addRepository("antomino678", "medicalclinic"))
                .thenThrow(FeignException.NotFound.class);

        // when and then
        mockMvc.perform(post("/repositories/antomino678/medicalclinic"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Repository not found"));
    }

    @Test
    void saveRepository_GithubUnavailable_BadGatewayReturned() throws Exception {
        // given
        when(repositoryImportService.addRepository("antomino678", "medicalclinic"))
                .thenThrow(FeignException.class);

        // when and then
        mockMvc.perform(post("/repositories/antomino678/medicalclinic"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.message").value("GitHub API is unavailable"));
    }
}
