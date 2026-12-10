package com.antomino678.github_proxy.service;

import com.antomino678.github_proxy.dto.RepositoryInfoDto;
import com.antomino678.github_proxy.exception.RepositoryNotFoundException;
import com.antomino678.github_proxy.mapper.RepositoryMapper;
import com.antomino678.github_proxy.model.RepositoryEntity;
import com.antomino678.github_proxy.repository.RepositoryJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

public class LocalRepositoryServiceTest {
    private LocalRepositoryService localRepositoryService;
    private RepositoryJpaRepository repositoryJpaRepository;

    @BeforeEach
    void setup() {
        this.repositoryJpaRepository = Mockito.mock(RepositoryJpaRepository.class);
        this.localRepositoryService = new LocalRepositoryService(repositoryJpaRepository, Mappers.getMapper(RepositoryMapper.class));
    }

    @Test
    void getRepository_RepositorySaved_RepositoryReturned() {
        // given
        Instant createdAt = Instant.parse("2025-01-15T10:30:00Z");
        when(repositoryJpaRepository.findByFullNameIgnoreCase("antomino678/medicalclinic"))
                .thenReturn(Optional.of(new RepositoryEntity("antomino678/medicalclinic",
                        "Medical clinic API",
                        "https://github.com/antomino678/medicalclinic",
                        50L,
                        createdAt)));

        // when
        RepositoryInfoDto result = localRepositoryService.getRepository("antomino678", "medicalclinic");

        // then
        assertEquals("antomino678/medicalclinic", result.fullName());
        assertEquals("Medical clinic API", result.description());
        assertEquals("https://github.com/antomino678/medicalclinic", result.cloneUrl());
        assertEquals(50L, result.stars());
        assertEquals(createdAt, result.createdAt());
    }

    @Test
    void getRepository_RepositoryNotSaved_ExceptionThrown() {
        // given
        when(repositoryJpaRepository.findByFullNameIgnoreCase("antomino678/medicalclinic"))
                .thenReturn(Optional.empty());

        // when and then
        assertThrows(RepositoryNotFoundException.class, () -> localRepositoryService.getRepository("antomino678", "medicalclinic"));
    }
}
