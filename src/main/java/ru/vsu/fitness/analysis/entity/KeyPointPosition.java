package ru.vsu.fitness.analysis.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;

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
    private String keyPointName;
    private Float x;
    private Float y;
    private Float z;
    private Float confidence;

    public KeyPointPosition(String leftShoulder, float v, float v1, float v2, float v3) {
        keyPointName = leftShoulder;
        x = v; y = v1; z = v2; confidence = v3;
    }
}
