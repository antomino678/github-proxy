package com.antomino678.github_proxy.config;

import feign.Response;
import feign.RetryableException;
import feign.codec.DefaultErrorDecoder;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;

import java.util.Set;

@Slf4j
public class CustomErrorDecoder implements ErrorDecoder {
    private static final Set<Integer> RETRYABLE_STATUSES = Set.of(502, 503, 504);
    private final ErrorDecoder defaultErrorDecoder = new DefaultErrorDecoder();

    @Override
    public Exception decode(String methodKey, Response response) {
        Exception exception = defaultErrorDecoder.decode(methodKey, response);
        if (RETRYABLE_STATUSES.contains(response.status())) {
            log.warn("GitHub API returned {} for {}, request will be retried", response.status(), methodKey);
            return new RetryableException(response.status(),
                    exception.getMessage(),
                    response.request().httpMethod(),
                    exception,
                    response.request());
        }
        return exception;
    }
}
