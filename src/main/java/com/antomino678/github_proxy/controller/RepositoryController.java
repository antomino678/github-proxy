package com.antomino678.github_proxy.controller;

import com.antomino678.github_proxy.dto.ErrorMessageDto;
import com.antomino678.github_proxy.dto.RepositoryInfoDto;
import com.antomino678.github_proxy.service.RepositoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Repositories", description = "GitHub repository details")
@RestController
@RequestMapping("/repositories")
@RequiredArgsConstructor
public class RepositoryController {
    private final RepositoryService repositoryService;

    @Operation(summary = "Get GitHub repository details")
    @ApiResponse(responseCode = "200", description = "Repository found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RepositoryInfoDto.class)))
    @ApiResponse(responseCode = "404", description = "Repository not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessageDto.class)))
    @ApiResponse(responseCode = "502", description = "GitHub API is unavailable",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessageDto.class)))
    @GetMapping("/{owner}/{repository}")
    public RepositoryInfoDto getRepository(@PathVariable("owner") String owner, @PathVariable("repository") String repository) {
        return repositoryService.getRepository(owner, repository);
    }
}
