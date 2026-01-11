package com.atipera.github_proxy.dto;

public record ErrorResponse(
        int status,
        String message
) {}
