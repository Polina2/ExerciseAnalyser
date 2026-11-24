package ru.vsu.fitness.analysis.dto;

import ru.vsu.fitness.analysis.entity.PoseData;

public record BestPoseData(
        PoseData poseData,
        Float score
) {
}
