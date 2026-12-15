package com.antomino678.github_proxy.exception;

import org.springframework.http.HttpStatus;

public class GithubUnavailableException extends GithubProxyException {
    public GithubUnavailableException(String owner, String repository) {
        super("GitHub API is unavailable and repository owned by: " + owner + ", named: " + repository
                + " is not available in local database", HttpStatus.SERVICE_UNAVAILABLE);
    }
}
