package ru.vsu.fitness.analysis.dto;

import lombok.Getter;


public record KeyPoint(
        @Getter
        String name,
        @Getter
        Float x,
        @Getter
        Float y,
        @Getter
        Float z,
        @Getter
        Float confidence
) {
}
