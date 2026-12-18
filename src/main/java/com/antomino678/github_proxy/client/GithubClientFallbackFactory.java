package com.antomino678.github_proxy.client;

import com.antomino678.github_proxy.exception.GithubUnavailableException;
import com.antomino678.github_proxy.mapper.RepositoryMapper;
import com.antomino678.github_proxy.repository.RepositoryJpaRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class GithubClientFallbackFactory implements FallbackFactory<GithubClient> {
    private final RepositoryJpaRepository repositoryJpaRepository;
    private final RepositoryMapper repositoryMapper;

    @Override
    public GithubClient create(Throwable cause) {
        return ((owner, repository) -> {
            if (cause instanceof FeignException.NotFound notFound) {
                throw notFound;
            }
            log.warn("GitHub API call failed ({}), falling back to local database", cause.getMessage());
            return repositoryJpaRepository.findByFullNameIgnoreCase(owner + "/" + repository)
                    .map(repositoryMapper::toGithubRepositoryDto)
                    .orElseThrow(() -> new GithubUnavailableException(owner, repository));
        });
    }
}
