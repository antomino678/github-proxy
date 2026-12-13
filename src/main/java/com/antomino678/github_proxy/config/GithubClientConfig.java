package com.antomino678.github_proxy.config;

import feign.DefaultRetryer;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

public class GithubClientConfig {
    @Bean
    public Retryer retryer() {
        return new DefaultRetryer(100L, 3000L, 3);
    }

    @Bean
    public ErrorDecoder errorDecoder() {
        return new CustomErrorDecoder();
    }
}
