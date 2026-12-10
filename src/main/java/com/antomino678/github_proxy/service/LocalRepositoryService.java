package com.antomino678.github_proxy.service;

import com.antomino678.github_proxy.dto.RepositoryInfoDto;
import com.antomino678.github_proxy.exception.RepositoryNotFoundException;
import com.antomino678.github_proxy.mapper.RepositoryMapper;
import com.antomino678.github_proxy.repository.RepositoryJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class LocalRepositoryService {
    private final RepositoryJpaRepository repositoryJpaRepository;
    private final RepositoryMapper repositoryMapper;

    public RepositoryInfoDto getRepository(String owner, String repository) {
        log.debug("Fetching repository from local database owned by: {}, named: {}", owner, repository);
        return repositoryJpaRepository.findByFullNameIgnoreCase(owner + "/" + repository)
                .map(repositoryMapper::toDto)
                .orElseThrow(() -> new RepositoryNotFoundException(owner, repository));
    }
}
