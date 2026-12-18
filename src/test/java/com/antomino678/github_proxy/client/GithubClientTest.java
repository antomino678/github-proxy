package com.antomino678.github_proxy.client;

import com.antomino678.github_proxy.dto.GithubRepositoryDto;
import com.antomino678.github_proxy.exception.GithubUnavailableException;
import com.antomino678.github_proxy.model.RepositoryEntity;
import com.antomino678.github_proxy.repository.RepositoryJpaRepository;
import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

import java.time.Instant;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@EnableWireMock(@ConfigureWireMock(
        baseUrlProperties = "github.api.url",
        filesUnderClasspath = "wiremock/github"))
public class GithubClientTest {
    @InjectWireMock
    WireMockServer wireMock;

    @Autowired
    GithubClient githubClient;

    @Autowired
    RepositoryJpaRepository repositoryJpaRepository;

    @BeforeEach
    void reset() {
        wireMock.resetAll();
        repositoryJpaRepository.deleteAll();
    }

    @Test
    void getRepository_RepositoryExists_RepositoryReturned() {
        wireMock.stubFor(get(urlEqualTo("/repos/antomino678/github-proxy"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("repos/github_repository_github-proxy.json")));

        assertThat(githubClient.getRepository("antomino678", "github-proxy")
                .fullName()).isEqualTo("antomino678/github-proxy");
        wireMock.verify(1, getRequestedFor(urlEqualTo("/repos/antomino678/github-proxy")));
    }

    @Test
    void getRepository_GithubFailsTwiceThenResponds_RepositoryReturnedAfterRetries() {
        wireMock.stubFor(get(urlEqualTo("/repos/antomino678/github-proxy")).inScenario("retry")
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("second-attempt"));
        wireMock.stubFor(get(urlEqualTo("/repos/antomino678/github-proxy")).inScenario("retry")
                .whenScenarioStateIs("second-attempt")
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("third-attempt"));
        wireMock.stubFor(get(urlEqualTo("/repos/antomino678/github-proxy")).inScenario("retry")
                .whenScenarioStateIs("third-attempt")
                .willReturn(aResponse()
                                .withStatus(200)
                                .withHeader("Content-Type", "application/json")
                                .withBodyFile("repos/github_repository_github-proxy.json")));

        assertThat(githubClient.getRepository("antomino678", "github-proxy")
                .fullName()).isEqualTo("antomino678/github-proxy");
        wireMock.verify(3, getRequestedFor(urlEqualTo("/repos/antomino678/github-proxy")));
    }

    @Test
    void getRepository_GithubFailsEveryTime_ExceptionThrownAfterRetries() {
        wireMock.stubFor(get(urlEqualTo("/repos/antomino678/github-proxy"))
                .willReturn(aResponse().withStatus(503)));

        assertThatThrownBy(() -> githubClient.getRepository("antomino678", "github-proxy"))
                .isInstanceOf(GithubUnavailableException.class);

        wireMock.verify(3, getRequestedFor(urlEqualTo("/repos/antomino678/github-proxy")));
    }

    @Test
    void getRepository_GithubUnavailableAndLocalCopyExists_LocalCopyReturned() {
        repositoryJpaRepository.save(new RepositoryEntity("antomino678/github-proxy",
                "Local copy",
                "https://github.com/antomino678/github-proxy",
                7L,
                Instant.parse("2025-01-15T10:30:00Z")));

        wireMock.stubFor(get(urlEqualTo("/repos/antomino678/github-proxy"))
                .willReturn(aResponse().withStatus(503)));

        GithubRepositoryDto result = githubClient.getRepository("antomino678", "github-proxy");

        assertThat(result.description()).isEqualTo("Local copy");
        assertThat(result.stars()).isEqualTo(7L);
        wireMock.verify(3, getRequestedFor(urlEqualTo("/repos/antomino678/github-proxy")));
    }
}
