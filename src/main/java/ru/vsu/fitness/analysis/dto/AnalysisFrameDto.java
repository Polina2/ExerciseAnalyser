package ru.vsu.fitness.analysis.dto;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record AnalysisFrameDto(
        UUID frameId,
        Integer frameNumber,
        Instant timestamp,
        Float similarityScore
) {
}
