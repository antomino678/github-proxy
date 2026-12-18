package com.antomino678.github_proxy.service;

import com.antomino678.github_proxy.client.GithubClient;
import com.antomino678.github_proxy.dto.GithubRepositoryDto;
import com.antomino678.github_proxy.dto.RepositoryInfoDto;
import com.antomino678.github_proxy.exception.RepositoryAlreadyExistsException;
import com.antomino678.github_proxy.mapper.RepositoryMapper;
import com.antomino678.github_proxy.model.RepositoryEntity;
import com.antomino678.github_proxy.repository.RepositoryJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.Mockito;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class RepositoryServiceTest {
    private RepositoryService repositoryService;
    private GithubClient githubClient;
    private RepositoryMapper repositoryMapper;
    private RepositoryJpaRepository repositoryJpaRepository;

    @BeforeEach
    void setup() {
        this.githubClient = Mockito.mock(GithubClient.class);
        this.repositoryJpaRepository = Mockito.mock(RepositoryJpaRepository.class);
        this.repositoryMapper = Mappers.getMapper(RepositoryMapper.class);
        this.repositoryService = new RepositoryService(githubClient, repositoryMapper, repositoryJpaRepository);
    }

    @Test
    void getRepository_RepositoryExists_RepositoryReturned() {
        // given
        Instant createdAt = Instant.parse("2025-01-15T10:30:00Z");
        when(githubClient.getRepository("antomino678", "medicalclinic"))
                .thenReturn(new GithubRepositoryDto("antomino678/medicalclinic",
                        "Medical clinic API",
                        "https://github.com/antomino678/medicalclinic",
                        50L,
                        createdAt));

        // when
        RepositoryInfoDto result = repositoryService.getRepository("antomino678", "medicalclinic");

        // then
        assertEquals("antomino678/medicalclinic", result.fullName());
        assertEquals("Medical clinic API", result.description());
        assertEquals("https://github.com/antomino678/medicalclinic", result.cloneUrl());
        assertEquals(50L, result.stars());
        assertEquals(createdAt, result.createdAt());
    }

    @Test
    void addRepository_RepositoryNotSaved_RepositorySavedAndReturned() {
        // given
        Instant createdAt = Instant.parse("2025-01-15T10:30:00Z");
        when(repositoryJpaRepository.existsByFullNameIgnoreCase("antomino678/medicalclinic")).thenReturn(false);
        when(githubClient.getRepository("antomino678", "medicalclinic"))
                .thenReturn(new GithubRepositoryDto("antomino678/medicalclinic",
                        "Medical clinic API",
                        "https://github.com/antomino678/medicalclinic",
                        50L,
                        createdAt));
        when(repositoryJpaRepository.save(any(RepositoryEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // when
        RepositoryInfoDto result = repositoryService.addRepository("antomino678", "medicalclinic");

        // then
        assertEquals("antomino678/medicalclinic", result.fullName());
        assertEquals("Medical clinic API", result.description());
        assertEquals("https://github.com/antomino678/medicalclinic", result.cloneUrl());
        assertEquals(50L, result.stars());
        assertEquals(createdAt, result.createdAt());
        verify(repositoryJpaRepository).save(any(RepositoryEntity.class));
    }

    @Test
    void addRepository_RepositoryAlreadySaved_ExceptionThrown() {
        // given
        when(repositoryJpaRepository.existsByFullNameIgnoreCase("antomino678/medicalclinic")).thenReturn(true);

        // when and then
        assertThrows(RepositoryAlreadyExistsException.class, () -> repositoryService.addRepository("antomino678", "medicalclinic"));
        verify(githubClient, never()).getRepository(anyString(), anyString());
        verify(repositoryJpaRepository, never()).save(any());
    }
}
