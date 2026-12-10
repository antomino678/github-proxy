package com.antomino678.github_proxy.exception;

import org.springframework.http.HttpStatus;

public class RepositoryAlreadyExistsException extends GithubProxyException {
    public RepositoryAlreadyExistsException(String owner, String repository) {
        super("Repository owned by: " + owner + ", named: " + repository + " already exists", HttpStatus.CONFLICT);
    }
}
