package com.antomino678.github_proxy.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record GithubRepositoryDto(
        @JsonProperty("full_name") String fullName,
        String description,
        @JsonProperty("clone_url") String cloneUrl,
        @JsonProperty("stargazers_count") long stars,
        @JsonProperty("created_at") Instant createdAt
) {
}
