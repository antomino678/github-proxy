package com.antomino678.github_proxy.client;

import com.antomino678.github_proxy.config.GithubClientConfig;
import com.antomino678.github_proxy.dto.GithubRepositoryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(value = "github",
        url = "https://api.github.com/",
        configuration = GithubClientConfig.class,
        fallbackFactory = GithubClientFallbackFactory.class
)
public interface GithubClient {
    @GetMapping("/repos/{owner}/{repository}")
    GithubRepositoryDto getRepository(@PathVariable("owner") String owner, @PathVariable("repository") String repository);
}
