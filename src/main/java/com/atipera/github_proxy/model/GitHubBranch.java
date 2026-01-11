package com.atipera.github_proxy.model;

public record GitHubBranch(
        String name,
        GitHubCommit commit
) {
}
