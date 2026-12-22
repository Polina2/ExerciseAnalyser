package ru.vsu.fitness.analysis.entity;

import jakarta.persistence.*;
import lombok.*;
import ru.vsu.fitness.analysis.entity.enums.PoseType;

import java.util.ArrayList;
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
    @OneToMany(mappedBy = "poseData", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<KeyPointPosition> keyPoints = new ArrayList<>();
    @OneToMany(mappedBy = "poseData", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AngleMeasurement> angles = new ArrayList<>();
    private Float confidenceScore;
    @Enumerated(EnumType.STRING)
    private PoseType type;

    public void addKeyPoint(KeyPointPosition keyPoint) {
        keyPoints.add(keyPoint);
        keyPoint.setPoseData(this);
    }

    public void addAngle(AngleMeasurement angle) {
        angles.add(angle);
        angle.setPoseData(this);
    }
}
