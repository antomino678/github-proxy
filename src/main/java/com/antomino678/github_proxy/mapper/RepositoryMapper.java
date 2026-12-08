package com.antomino678.github_proxy.mapper;

import com.antomino678.github_proxy.dto.GithubRepositoryDto;
import com.antomino678.github_proxy.dto.RepositoryInfoDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RepositoryMapper {
    RepositoryInfoDto toDto(GithubRepositoryDto githubRepositoryDto);
}
