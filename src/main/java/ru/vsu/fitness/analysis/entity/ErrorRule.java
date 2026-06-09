package ru.vsu.fitness.analysis.entity;

import lombok.*;

import ru.vsu.fitness.analysis.entity.enums.DeviationType;
import ru.vsu.fitness.analysis.entity.enums.SeverityLevel;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorRule {
    private UUID ruleId;
    private String exerciseType;
    private DeviationType deviationType;
    private Float threshold;
    private SeverityLevel severityLevel;
    private String description;
}
