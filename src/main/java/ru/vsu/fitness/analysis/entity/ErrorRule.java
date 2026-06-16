package ru.vsu.fitness.analysis.entity;

import jakarta.persistence.*;
import lombok.*;

import ru.vsu.fitness.analysis.entity.enums.DeviationType;
import ru.vsu.fitness.analysis.entity.enums.SeverityLevel;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class ErrorRule {
    @Id
    private UUID ruleId;
    private String exerciseType;
    @Enumerated(EnumType.STRING)
    private DeviationType deviationType;
    private Float threshold;
    @Enumerated(EnumType.STRING)
    private SeverityLevel severityLevel;
    private String description;
}
