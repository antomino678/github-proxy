package com.antomino678.github_proxy.exception;

import org.springframework.http.HttpStatus;

public class RepositoryNotFoundException extends GithubProxyException {
    public RepositoryNotFoundException(String owner, String repository) {
        super("Repository owned by: " + owner + ", named: " + repository + " not found in local database", HttpStatus.NOT_FOUND);
    }
}
