package ru.vsu.fitness.analysis.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.vsu.fitness.analysis.cache.PoseCache;
import ru.vsu.fitness.analysis.client.MLServiceClient;
import ru.vsu.fitness.analysis.dto.PoseDetectionRequest;
import ru.vsu.fitness.analysis.dto.PoseDetectionResponse;
import ru.vsu.fitness.analysis.entity.*;
import ru.vsu.fitness.analysis.entity.enums.DeviationType;
import ru.vsu.fitness.analysis.entity.enums.PoseType;
import ru.vsu.fitness.analysis.service.PoseAnalysisService;
import ru.vsu.fitness.analysis.service.factory.PoseDataFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MLBasedPoseAnalysisService implements PoseAnalysisService {
    private final MLServiceClient mlServiceClient;
    private final PoseDataFactory poseDataFactory;
    private final PoseCache poseCache;

    @Override
    public PoseData extractPoseFromFrame(byte[] frameData) {
        log.info("Extracting pose from frame");

        PoseDetectionRequest request = new PoseDetectionRequest(frameData);
        PoseDetectionResponse response = mlServiceClient.detectPose(request);

        PoseData poseData = poseDataFactory.createFromMLResponse(response);
        poseCache.store(poseData.getPoseId(), poseData);

        return poseData;
    }

    @Override
    public Float comparePoses(PoseData reference, PoseData detected) {
        log.info("Comparing poses");

        if (reference.getKeyPoints().size() != detected.getKeyPoints().size()) {
            return 0.0f;
        }

        float totalSimilarity = 0.0f;
        int pointCount = reference.getKeyPoints().size();

        for (int i = 0; i < pointCount; i++) {
            KeyPointPosition refPoint = reference.getKeyPoints().get(i);
            KeyPointPosition detPoint = detected.getKeyPoints().get(i);

            float distance = calculateDistance(refPoint, detPoint);
            float similarity = 1.0f / (1.0f + distance);
            totalSimilarity += similarity;
        }

        return totalSimilarity / pointCount;
    }

    @Override
    public List<Deviation> detectDeviations(PoseData reference, PoseData detected) {
        log.info("Detecting deviations");

        List<Deviation> deviations = new ArrayList<>();
        float threshold = 0.15f;

        for (int i = 0; i < reference.getKeyPoints().size(); i++) {
            KeyPointPosition refPoint = reference.getKeyPoints().get(i);
            KeyPointPosition detPoint = detected.getKeyPoints().get(i);

            float distance = calculateDistance(refPoint, detPoint);

            if (distance > threshold) {
                Deviation deviation = Deviation.builder()
                        .deviationId(UUID.randomUUID())
                        .type(DeviationType.POSITION)
                        .affectedPoint1(refPoint)
                        .affectedPoint2(detPoint)
                        .deviationValue(distance)
                        .errorRule(ErrorRule.builder()
                                .ruleId(UUID.randomUUID())
                                .deviationType(DeviationType.POSITION)
                                .threshold(threshold)
                                .build())
                        .build();

                deviations.add(deviation);
            }
        }

        // Проверка углов
        for (int i = 0; i < reference.getAngles().size(); i++) {
            AngleMeasurement refAngle = reference.getAngles().get(i);
            AngleMeasurement detAngle = detected.getAngles().get(i);

            float angleDiff = Math.abs(refAngle.getValue() - detAngle.getValue());

            if (angleDiff > 10.0f) { // 10 градусов порог
                Deviation deviation = Deviation.builder()
                        .deviationId(UUID.randomUUID())
                        .type(DeviationType.ANGLE)
                        .affectedPoint1(refAngle.getPosition())
                        .affectedPoint2(detAngle.getPosition())
                        .deviationValue(angleDiff)
                        .errorRule(ErrorRule.builder()
                                .ruleId(UUID.randomUUID())
                                .deviationType(DeviationType.ANGLE)
                                .threshold(threshold)
                                .build())
                        .build();

                deviations.add(deviation);
            }
        }

        return deviations;
    }

    @Override
    public CompensationPattern identifyCompensationPattern(Deviation deviation) {
        log.info("Identifying compensation pattern for deviation: {}", deviation.getDeviationId());

        String rootCause;
        String correctionGuidance = switch (deviation.getType()) {
            case ANGLE -> {
                rootCause = "Неправильный угол сустава";
                yield "Выровняйте угол сустава до эталонного значения";
            }
            case POSITION -> {
                rootCause = "Неправильное положение тела";
                yield "Скорректируйте положение тела согласно эталону";
            }
            case TIMING -> {
                rootCause = "Нарушение темпа выполнения";
                yield "Следуйте заданному темпу выполнения упражнения";
            }
            case SEQUENCE -> {
                rootCause = "Нарушение последовательности движений";
                yield "Выполняйте движения в правильной последовательности";
            }
            default -> {
                rootCause = "Неизвестная ошибка";
                yield "Повторите упражнение";
            }
        };

        return CompensationPattern.builder()
                .patternId(UUID.randomUUID())
                .primaryDeviation(deviation)
                .rootCause(rootCause)
                .correctionGuidance(correctionGuidance)
                .build();
    }

    @Override
    public boolean isConfidenceAcceptable(Float confidenceScore, PoseType type) {
        float threshold = type == PoseType.REFERENCE ? 0.9f : 0.7f;
        return confidenceScore != null && confidenceScore >= threshold;
    }

    private float calculateDistance(KeyPointPosition point1, KeyPointPosition point2) {
        float dx = point1.getX() - point2.getX();
        float dy = point1.getY() - point2.getY();
        float dz = (point1.getZ() != null ? point1.getZ() : 0) - (point2.getZ() != null ? point2.getZ() : 0);

        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
}
