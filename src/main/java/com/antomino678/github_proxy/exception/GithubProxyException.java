package com.antomino678.github_proxy.exception;

import org.springframework.http.HttpStatus;

public class GithubProxyException extends RuntimeException {
    private final HttpStatus httpStatus;

    public GithubProxyException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}
