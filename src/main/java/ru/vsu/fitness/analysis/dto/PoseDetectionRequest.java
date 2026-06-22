package ru.vsu.fitness.analysis.dto;

import lombok.Getter;

public record PoseDetectionRequest(
        @Getter
        byte[] frameData
) {
}
