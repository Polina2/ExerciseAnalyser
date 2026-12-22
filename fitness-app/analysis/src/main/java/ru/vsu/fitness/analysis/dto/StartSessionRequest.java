package ru.vsu.fitness.analysis.dto;

import lombok.Getter;

import java.util.UUID;


public record StartSessionRequest(
        @Getter
        UUID exerciseId,
        @Getter
        String videoStreamId
) {
}
