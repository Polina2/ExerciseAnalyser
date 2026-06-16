package ru.vsu.fitness.analysis.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class AnalysisResult {
    @Id
    private UUID resultId;
    private UUID sessionId;
    private Float overallScore;
    @OneToMany
    private List<Deviation> errors;
    @OneToMany
    private List<CompensationPattern> compensationPatterns;
    private String summaryFeedback;
    private LocalDateTime generatedAt;
}
