package ru.vsu.fitness.analysis.dto;

import java.util.UUID;

public record GetResultRequest(
        UUID sessionId
) {
}
