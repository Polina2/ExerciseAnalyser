package ru.vsu.fitness.analysis.dto;

import lombok.Builder;

import java.util.UUID;

@Builder
public record CompensationPatternDto(
        UUID patternId,
        String rootCause,
        String correctionGuidance,
        String deviationType
) {
}
