package com.antomino678.github_proxy.exception;

import com.antomino678.github_proxy.dto.ErrorMessageDto;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GithubProxyExceptionHandler {
    @ExceptionHandler(FeignException.NotFound.class)
    ResponseEntity<ErrorMessageDto> handleNotFoundException(FeignException.NotFound exception) {
        log.warn("Request failed with status {}: {}", HttpStatus.NOT_FOUND, "Repository not found");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorMessageDto("Repository not found"));
    }

    @ExceptionHandler(FeignException.class)
    ResponseEntity<ErrorMessageDto> handleGithubError(FeignException exception) {
        log.error("GitHub API error, status: {}", exception.status(), exception);
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(new ErrorMessageDto("GitHub API is unavailable"));
    }
}
