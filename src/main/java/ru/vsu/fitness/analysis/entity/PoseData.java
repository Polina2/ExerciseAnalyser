package ru.vsu.fitness.analysis.entity;

import lombok.*;
import ru.vsu.fitness.analysis.entity.enums.PoseType;

import java.util.UUID;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PoseData {
    private UUID poseId;
    private List<KeyPointPosition> keyPoints;
    private List<AngleMeasurement> angles;
    private Float confidenceScore;
    private PoseType type;
}
