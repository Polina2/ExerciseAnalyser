package ru.vsu.fitness.analysis.dto;

import java.util.UUID;

public record StreamAnalysisRequest(
        UUID sessionId
) {
}
