package ru.vsu.fitness.analysis.entity;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompensationPattern {
    private UUID patternId;
    private Deviation primaryDeviation;
    private List<Deviation> compensatoryDeviations;
    private String rootCause;
    private String correctionGuidance;
}
