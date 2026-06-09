package ru.vsu.fitness.analysis.dto;

import java.util.UUID;

public record StartSessionRequest(
        UUID exerciseId,
        String videoStreamId
) {
}
