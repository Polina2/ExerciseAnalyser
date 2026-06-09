package ru.vsu.fitness.analysis.entity;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KeyPointPosition {
    private String keyPointName;
    private Float x;
    private Float y;
    private Float z;
    private Float confidence;
    private PoseData poseData;
}
