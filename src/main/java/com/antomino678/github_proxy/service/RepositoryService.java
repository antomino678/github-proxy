package com.antomino678.github_proxy.service;

import com.antomino678.github_proxy.client.GithubClient;
import com.antomino678.github_proxy.dto.GithubRepositoryDto;
import com.antomino678.github_proxy.dto.RepositoryInfoDto;
import com.antomino678.github_proxy.exception.RepositoryAlreadyExistsException;
import com.antomino678.github_proxy.mapper.RepositoryMapper;
import com.antomino678.github_proxy.model.RepositoryEntity;
import com.antomino678.github_proxy.repository.RepositoryJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class RepositoryService {
    private final GithubClient githubClient;
    private final RepositoryMapper repositoryMapper;
    private final RepositoryJpaRepository repositoryJpaRepository;

    public RepositoryInfoDto getRepository(String owner, String repo) {
        log.debug("Fetching repository owned by: {}, named: {}", owner, repo);
        return repositoryMapper.toDto(githubClient.getRepository(owner, repo));
    }

    public RepositoryInfoDto addRepository(String owner, String repository) {
        log.debug("Adding repository owned by: {}, named: {}", owner, repository);
        if (repositoryJpaRepository.existsByFullNameIgnoreCase(owner + "/" + repository)) {
            throw new RepositoryAlreadyExistsException(owner, repository);
        }
        GithubRepositoryDto githubRepositoryDto = githubClient.getRepository(owner, repository);
        RepositoryEntity saved = repositoryJpaRepository.save(repositoryMapper.toEntity(githubRepositoryDto));
        return repositoryMapper.toDto(saved);
    }
}
