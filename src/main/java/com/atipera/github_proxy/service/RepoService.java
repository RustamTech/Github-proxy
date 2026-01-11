package com.atipera.github_proxy.service;

import com.atipera.github_proxy.dto.BranchDetails;
import com.atipera.github_proxy.dto.RepoDetails;
import com.atipera.github_proxy.model.GitHubBranch;
import com.atipera.github_proxy.model.GitHubRepo;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RepoService {
  private final GitHubClient gitHubClient;

  public RepoService(GitHubClient gitHubClient) {
    this.gitHubClient = gitHubClient;
  }

  public List<RepoDetails> getUserRepositories(String username) {
    List<GitHubRepo> allRepos = gitHubClient.getRepositories(username);
    return allRepos.stream()
            .filter(repo -> !repo.fork())
            .map(repo -> mapToRepoDetails(repo, username))
            .collect(Collectors.toList());
  }

  private RepoDetails mapToRepoDetails(GitHubRepo repo, String username) {
    String ownerLogin = repo.owner() != null ? repo.owner().login() : username;
    List<GitHubBranch> gitHubBranches = gitHubClient.getBranches(ownerLogin, repo.name());

    List<BranchDetails> branchDetails = gitHubBranches.stream()
            .map(this::mapToBranchDetails)
            .collect(Collectors.toList());

    return new RepoDetails(
            repo.name(),
            ownerLogin,
            branchDetails
    );
  }

  private BranchDetails mapToBranchDetails(GitHubBranch branch) {
    String commitSha = branch.commit() != null ? branch.commit().sha() : "N/A";
    return new BranchDetails(
            branch.name(),
            commitSha
    );
  }
}