package ru.vsu.fitness.analysis.entity;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalysisResult {
    private UUID resultId;
    private UUID sessionId;
    private Float overallScore;
    private List<Deviation> criticalErrors;
    private List<Deviation> minorErrors;
    private List<CompensationPattern> compensationPatterns;
    private String summaryFeedback;
    private LocalDateTime generatedAt;
}
