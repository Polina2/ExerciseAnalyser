package ru.vsu.fitness.analysis.service.factory;

import org.springframework.stereotype.Component;
import ru.vsu.fitness.analysis.dto.PoseDetectionResponse;
import ru.vsu.fitness.analysis.entity.KeyPointPosition;
import ru.vsu.fitness.analysis.entity.PoseData;
import ru.vsu.fitness.analysis.entity.enums.PoseType;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class PoseDataFactory {
    public PoseData createFromMLResponse(PoseDetectionResponse response) {
        List<KeyPointPosition> keyPoints = response.getKeyPoints().stream()
                .map(kp -> new KeyPointPosition(
                        kp.getName(),
                        kp.getX(),
                        kp.getY(),
                        kp.getZ(),
                        kp.getConfidence()
                ))
                .collect(Collectors.toList());

        return PoseData.builder()
                .poseId(UUID.randomUUID())
                .keyPoints(keyPoints)
                .confidenceScore(response.getConfidence())
                .type(PoseType.DETECTED)
                .build();
    }

    public PoseData normalizePose(PoseData pose, String userData) {
        // Нормализация позы относительно роста пользователя
        // Упрощенная реализация
        return pose;
    }
}
