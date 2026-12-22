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
        PoseData poseData = PoseData.builder()
                .poseId(UUID.randomUUID())
                .confidenceScore(response.getConfidence())
                .type(PoseType.DETECTED)
                .build();

        // Создаем ключевые точки и сразу устанавливаем связь с PoseData
        List<KeyPointPosition> keyPoints = response.getKeyPoints().stream()
                .map(kp -> KeyPointPosition.builder()
                        .pointId(UUID.randomUUID())
                        .keyPointName(kp.getName())
                        .x(kp.getX())
                        .y(kp.getY())
                        .z(kp.getZ() != null ? kp.getZ() : 0f)
                        .confidence(kp.getConfidence())
                        .poseData(poseData)
                        .build())
                .toList();

//        poseData.setKeyPoints(keyPoints);
        keyPoints.forEach(poseData::addKeyPoint);

        return poseData;
    }

    public PoseData normalizePose(PoseData pose, String userData) {
        // Нормализация позы относительно роста пользователя
        // Упрощенная реализация
        return pose;
    }
}
