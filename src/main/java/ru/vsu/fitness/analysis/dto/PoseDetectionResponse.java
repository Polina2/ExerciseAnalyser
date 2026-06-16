package ru.vsu.fitness.analysis.dto;

import lombok.Getter;

import java.util.List;


public record PoseDetectionResponse(
        @Getter
        List<KeyPoint> keyPoints,
        @Getter
        Float confidence
) {
}
