package com.atipera.github_proxy.service;

import org.springframework.web.client.RestTemplate;
import com.atipera.github_proxy.exception.UserNotFoundException;
import com.atipera.github_proxy.model.GitHubBranch;
import com.atipera.github_proxy.model.GitHubRepo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;

@Component
public class GitHubClient {
  private final RestTemplate restTemplate;
  @Value("${github.api.url:https://api.github.com}")
  private String githubApiBaseUrl;

  public GitHubClient(RestTemplate restTemplate) {
    this.restTemplate = restTemplate;
  }

  public List<GitHubRepo> getRepositories(String username) {
    String url = githubApiBaseUrl + "/users/{username}/repos";

    try {
      ResponseEntity<List<GitHubRepo>> response = restTemplate.exchange(
              url,
              HttpMethod.GET,
              null,
              new ParameterizedTypeReference<List<GitHubRepo>>() {},
              username
      );

      return response.getBody();

    } catch (HttpClientErrorException.NotFound ex) {
      throw new UserNotFoundException(username);
    }
  }

  public List<GitHubBranch> getBranches(String owner, String repoName) {
    String url = githubApiBaseUrl + "/repos/{owner}/{repoName}/branches";

    ResponseEntity<List<GitHubBranch>> response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<List<GitHubBranch>>() {},
            owner, repoName
    );

    return response.getBody();
  }
}
