package com.antomino678.github_proxy.controller;

import com.antomino678.github_proxy.dto.ErrorMessageDto;
import com.antomino678.github_proxy.dto.RepositoryInfoDto;
import com.antomino678.github_proxy.service.LocalRepositoryService;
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

@Tag(name = "Local repositories", description = "Repository details saved in local database")
@RestController
@RequestMapping("/local/repositories")
@RequiredArgsConstructor
public class LocalRepositoryController {

    private final LocalRepositoryService localRepositoryService;

    @Operation(summary = "Get repository details from local database")
    @ApiResponse(responseCode = "200", description = "Repository found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RepositoryInfoDto.class)))
    @ApiResponse(responseCode = "404", description = "Repository not found in local database",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessageDto.class)))
    @GetMapping("/{owner}/{repository-name}")
    public RepositoryInfoDto getRepository(@PathVariable String owner, @PathVariable("repository-name") String repositoryName) {
        return localRepositoryService.getRepository(owner, repositoryName);
    }
}
