package ru.vsu.fitness.analysis.dto;

import ru.vsu.fitness.analysis.entity.enums.AnalysisStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record AnalysisSessionDto(
        UUID sessionId,
        String userId,
        UUID exerciseId,
        AnalysisStatus status,
        LocalDateTime startTime,
        LocalDateTime endTime
) {
}
