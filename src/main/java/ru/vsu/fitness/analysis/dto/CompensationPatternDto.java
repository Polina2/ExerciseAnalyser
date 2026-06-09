package ru.vsu.fitness.analysis.dto;

import java.util.UUID;

public record CompensationPatternDto(
        UUID patternId,
        String rootCause,
        String correctionGuidance,
        String deviationType
) {
}
