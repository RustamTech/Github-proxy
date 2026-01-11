package com.atipera.github_proxy.controller;

import org.springframework.web.bind.annotation.RestController;

import com.atipera.github_proxy.dto.RepoDetails;
import com.atipera.github_proxy.service.RepoService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
@RestController
public class RepoController {
  private final RepoService repoService;

  public RepoController(RepoService repoService) {
    this.repoService = repoService;
  }

  @GetMapping(value = "/users/{username}/repositories", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<List<RepoDetails>> getRepositoriesByUsername(
          @PathVariable String username
  ) {
    List<RepoDetails> repos = repoService.getUserRepositories(username);
    return ResponseEntity.ok(repos);
  }
}
