package ru.vsu.fitness.analysis.client;

import ru.vsu.fitness.analysis.entity.PoseData;

import java.util.UUID;

public interface ExerciseServiceClient {
    PoseData getReferencePose(UUID exerciseId);
}
