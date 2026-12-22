package ru.vsu.fitness.analysis.client;

import ru.vsu.fitness.analysis.entity.PoseData;

import java.util.List;
import java.util.UUID;

public interface ExerciseServiceClient {
    List<PoseData> getReferencePose(UUID exerciseId);
}
