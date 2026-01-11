package com.atipera.github_proxy.model;

public record GitHubRepo(
        String name,
        GitHubOwner owner,
        boolean fork
) {
}
