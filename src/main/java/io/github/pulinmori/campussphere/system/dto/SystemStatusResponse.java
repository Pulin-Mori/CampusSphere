package io.github.pulinmori.campussphere.system.dto;

public record SystemStatusResponse(
        String application,
        String status,
        String apiVersion
) {
}