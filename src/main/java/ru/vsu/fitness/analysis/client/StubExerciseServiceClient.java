package ru.vsu.fitness.analysis.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.vsu.fitness.analysis.entity.AngleMeasurement;
import ru.vsu.fitness.analysis.entity.KeyPointPosition;
import ru.vsu.fitness.analysis.entity.PoseData;
import ru.vsu.fitness.analysis.entity.enums.PoseType;

import java.util.List;
import java.util.UUID;

@Slf4j
@Component
public class StubExerciseServiceClient implements ExerciseServiceClient {
    @Override
    public PoseData getReferencePose(UUID exerciseId) {
        log.info("Getting reference pose for exercise: {}", exerciseId);

        // Возвращаем эталонную позу для упражнения
        return PoseData.builder()
                .poseId(UUID.randomUUID())
                .keyPoints(List.of(
                        new KeyPointPosition("left_shoulder", 0.3f, 0.4f, 0.0f, 0.95f),
                        new KeyPointPosition("right_shoulder", 0.7f, 0.4f, 0.0f, 0.95f),
                        new KeyPointPosition("left_elbow", 0.2f, 0.6f, 0.0f, 0.90f),
                        new KeyPointPosition("right_elbow", 0.8f, 0.6f, 0.0f, 0.90f),
                        new KeyPointPosition("left_hip", 0.35f, 0.7f, 0.0f, 0.92f),
                        new KeyPointPosition("right_hip", 0.65f, 0.7f, 0.0f, 0.92f)
                ))
                .angles(List.of(
                        new AngleMeasurement(UUID.randomUUID(), "left_elbow_angle", 90.0f,
                                KeyPointPosition.builder().keyPointName("left_elbow").build()),
                        new AngleMeasurement(UUID.randomUUID(), "right_elbow_angle", 90.0f,
                                KeyPointPosition.builder().keyPointName("right_elbow").build())
                ))
                .confidenceScore(0.98f)
                .type(PoseType.REFERENCE)
                .build();
    }
}
