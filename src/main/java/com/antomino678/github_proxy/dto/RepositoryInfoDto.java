package com.antomino678.github_proxy.dto;

import java.time.Instant;

public record RepositoryInfoDto(
        String fullName,
        String description,
        String cloneUrl,
        long stars,
        Instant createdAt
        ) {
}
