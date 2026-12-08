package com.antomino678.github_proxy.service;

import com.antomino678.github_proxy.client.GithubClient;
import com.antomino678.github_proxy.dto.GithubRepositoryDto;
import com.antomino678.github_proxy.dto.RepositoryInfoDto;
import com.antomino678.github_proxy.mapper.RepositoryMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.Mockito;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

public class RepositoryServiceTest {
    private RepositoryService repositoryService;
    private GithubClient githubClient;
    private RepositoryMapper repositoryMapper;

    @BeforeEach
    void setup() {
        this.githubClient = Mockito.mock(GithubClient.class);
        this.repositoryMapper = Mappers.getMapper(RepositoryMapper.class);
        this.repositoryService = new RepositoryService(githubClient, repositoryMapper);
    }

    @Test
    void getRepository_RepositoryExists_RepositoryReturned() {
        // given
        Instant createdAt = Instant.parse("2025-01-15T10:30:00Z");
        when(githubClient.getRepository("antomino678", "medicalclinic"))
                .thenReturn(new GithubRepositoryDto("antomino678/medicalclinic",
                        "Medical clinic API",
                        "https://github.com/antomino678/medicalclinic.git",
                        50L,
                        createdAt));

        // when
        RepositoryInfoDto result = repositoryService.getRepository("antomino678", "medicalclinic");

        // then
        assertEquals("antomino678/medicalclinic", result.fullName());
        assertEquals("Medical clinic API", result.description());
        assertEquals("https://github.com/antomino678/medicalclinic.git", result.cloneUrl());
        assertEquals(50L, result.stars());
        assertEquals(createdAt, result.createdAt());
    }
}
