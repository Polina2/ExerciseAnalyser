package ru.vsu.fitness.analysis.entity;

import jakarta.annotation.Generated;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.boot.jaxb.mapping.GenerationTiming;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class KeyPointPosition {
    @Id
    private UUID pointId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pose_id")
    private PoseData poseData;
    private String keyPointName;
    private Float x;
    private Float y;
    private Float z;
    private Float confidence;

    public KeyPointPosition(String leftShoulder, float v, float v1, float v2, float v3) {
        pointId = UUID.randomUUID();
        keyPointName = leftShoulder;
        x = v; y = v1; z = v2; confidence = v3;
    }
}
