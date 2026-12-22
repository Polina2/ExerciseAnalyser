package ru.vsu.fitness.analysis.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class AngleMeasurement {
    @Id
    private UUID angleId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pose_id")
    private PoseData poseData;
    private String angleName;
    private Float value;
    private String position;

    public AngleMeasurement(UUID angleId, String angleName, Float value, String position) {
        this.angleId = angleId;
        this.angleName = angleName;
        this.value = value;
        this.position = position;
    }
}
