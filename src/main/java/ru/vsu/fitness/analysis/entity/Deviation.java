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
public class Deviation {
    private UUID deviationId;
    private DeviationType type;
    private PointPair affectedPoints;
    private Float deviationValue;
    private Float allowedThreshold;
    private SeverityLevel severity;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PointPair {
        private String point1;
        private String point2;
    }
}