package ru.vsu.fitness.analysis.dto;

import lombok.Builder;
import lombok.Getter;

@Builder
public record StreamFeedbackEvent(
        @Getter
        String eventType,
        Integer frameNumber,
        Float similarityScore,
        String message,
        Float overallScore,
        Integer errorsCount
) {
}
