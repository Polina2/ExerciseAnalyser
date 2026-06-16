package ru.vsu.fitness.analysis.dto;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Builder
public record AnalysisResultDto(
        UUID resultId,
        UUID sessionId,
        Float overallScore,
        Integer errorsCount,
        String summaryFeedback,
        LocalDateTime generatedAt,
        List<CompensationPatternDto> patterns
) {
}
