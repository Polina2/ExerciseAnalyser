package ru.vsu.fitness.analysis.entity;

import jakarta.persistence.*;
import lombok.*;
import ru.vsu.fitness.analysis.entity.enums.PoseType;

import java.util.UUID;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class PoseData {
    @Id
    private UUID poseId;
    @OneToMany
    private List<KeyPointPosition> keyPoints;
    @OneToMany
    private List<AngleMeasurement> angles;
    private Float confidenceScore;
    @Enumerated(EnumType.STRING)
    private PoseType type;
}
