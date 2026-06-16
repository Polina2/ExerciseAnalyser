package ru.vsu.fitness.analysis.entity;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KeyPointPosition {
    private UUID pointId;
    private String keyPointName;
    private Float x;
    private Float y;
    private Float z;
    private Float confidence;

    public KeyPointPosition(String leftShoulder, float v, float v1, float v2, float v3) {
    }
}
