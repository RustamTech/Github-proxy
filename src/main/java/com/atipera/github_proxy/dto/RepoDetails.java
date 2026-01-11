package com.atipera.github_proxy.dto;

import java.util.List;

public record RepoDetails(
        String repositoryName,
        String ownerLogin,
        List<BranchDetails> branches
)
{}
