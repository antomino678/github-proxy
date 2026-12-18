package com.antomino678.github_proxy.mapper;

import com.antomino678.github_proxy.dto.GithubRepositoryDto;
import com.antomino678.github_proxy.dto.RepositoryInfoDto;
import com.antomino678.github_proxy.model.RepositoryEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RepositoryMapper {
    RepositoryInfoDto toDto(GithubRepositoryDto githubRepositoryDto);
    RepositoryInfoDto toDto(RepositoryEntity repositoryEntity);
    RepositoryEntity toEntity(GithubRepositoryDto githubRepositoryDto);
    GithubRepositoryDto toGithubRepositoryDto(RepositoryEntity repositoryEntity);
}
