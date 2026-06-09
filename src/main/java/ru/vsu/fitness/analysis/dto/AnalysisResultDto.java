package ru.vsu.fitness.analysis.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record AnalysisResultDto(
        UUID resultId,
        UUID sessionId,
        Float overallScore,
        Integer criticalErrorsCount,
        Integer minorErrorsCount,
        String summaryFeedback,
        LocalDateTime generatedAt,
        List<CompensationPatternDto> patterns
) {
}
