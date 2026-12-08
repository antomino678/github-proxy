package com.antomino678.github_proxy.service;

import com.antomino678.github_proxy.client.GithubClient;
import com.antomino678.github_proxy.dto.RepositoryInfoDto;
import com.antomino678.github_proxy.mapper.RepositoryMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class RepositoryService {
    private final GithubClient githubClient;
    private final RepositoryMapper repositoryMapper;

    public RepositoryInfoDto getRepository(String owner, String repo) {
        log.debug("Fetching repository owned by: {}, named: {}", owner, repo);
        return repositoryMapper.toDto(githubClient.getRepository(owner, repo));
    }
}
