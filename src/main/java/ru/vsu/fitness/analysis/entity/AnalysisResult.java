package ru.vsu.fitness.analysis.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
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
    @OneToMany(mappedBy = "result", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Deviation> errors = new ArrayList<>();
    @OneToMany(mappedBy = "result", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CompensationPattern> compensationPatterns = new ArrayList<>();
    private String summaryFeedback;
    private LocalDateTime generatedAt;
}
