package ru.vsu.fitness.analysis.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.vsu.fitness.analysis.cache.PoseCache;
import ru.vsu.fitness.analysis.client.MLServiceClient;
import ru.vsu.fitness.analysis.dto.BestPoseData;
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

        List<AngleMeasurement> angles = calculateAngles(poseData.getKeyPoints());
        angles.forEach(angle -> angle.setPoseData(poseData));
//        poseData.setAngles(angles);
        angles.forEach(poseData::addAngle);

        poseCache.store(poseData.getPoseId(), poseData);

        return poseData;
    }

    private List<AngleMeasurement> calculateAngles(List<KeyPointPosition> keyPoints) {
        log.debug("Calculating angles for {} key points", keyPoints.size());

        List<AngleMeasurement> angles = new ArrayList<>();

        // Определяем стандартные суставные углы
        // Формат: [название_угла, точка_A, точка_B(вершина), точка_C]
        String[][] angleDefinitions = {
                {"left_elbow_angle", "left_shoulder", "left_elbow", "left_wrist"},
                {"right_elbow_angle", "right_shoulder", "right_elbow", "right_wrist"},
                {"left_knee_angle", "left_hip", "left_knee", "left_ankle"},
                {"right_knee_angle", "right_hip", "right_knee", "right_ankle"},
                {"left_shoulder_angle", "left_elbow", "left_shoulder", "left_hip"},
                {"right_shoulder_angle", "right_elbow", "right_shoulder", "right_hip"},
                {"left_hip_angle", "left_shoulder", "left_hip", "left_knee"},
                {"right_hip_angle", "right_shoulder", "right_hip", "right_knee"}
        };

        for (String[] definition : angleDefinitions) {
            String angleName = definition[0];
            String pointAName = definition[1];
            String pointBName = definition[2]; // Вершина угла
            String pointCName = definition[3];

            KeyPointPosition pointA = findKeyPointByName(keyPoints, pointAName);
            KeyPointPosition pointB = findKeyPointByName(keyPoints, pointBName);
            KeyPointPosition pointC = findKeyPointByName(keyPoints, pointCName);

            if (pointA != null && pointB != null && pointC != null) {
                float angle = calculateAngle(pointA, pointB, pointC);

                AngleMeasurement measurement = AngleMeasurement.builder()
                        .angleId(UUID.randomUUID())
                        .angleName(angleName)
                        .value(angle)
                        .position(pointB.getKeyPointName()) // Сохраняем вершину угла
                        .build();

                angles.add(measurement);
                log.debug("Calculated {}: {} degrees", angleName, angle);
            } else {
                log.warn("Missing key points for angle calculation: {} (A={}, B={}, C={})",
                        angleName, pointAName, pointBName, pointCName);
            }
        }

        log.info("Calculated {} angles", angles.size());
        return angles;
    }

    /**
     * Вычисляет угол между тремя точками в градусах.
     * Угол вычисляется в точке B между векторами BA и BC.
     *
     * @param pointA первая точка
     * @param pointB вершина угла
     * @param pointC третья точка
     * @return угол в градусах (0-180)
     */
    private float calculateAngle(KeyPointPosition pointA, KeyPointPosition pointB, KeyPointPosition pointC) {
        // Вектор BA (от B к A)
        float baX = pointA.getX() - pointB.getX();
        float baY = pointA.getY() - pointB.getY();
        float baZ = pointA.getZ() != null ? pointA.getZ() - pointB.getZ() : 0f;

        // Вектор BC (от B к C)
        float bcX = pointC.getX() - pointB.getX();
        float bcY = pointC.getY() - pointB.getY();
        float bcZ = pointC.getZ() != null ? pointC.getZ() - pointB.getZ() : 0f;

        // Скалярное произведение BA · BC
        float dotProduct = baX * bcX + baY * bcY + baZ * bcZ;

        // Длины векторов
        float magnitudeBA = (float) Math.sqrt(baX * baX + baY * baY + baZ * baZ);
        float magnitudeBC = (float) Math.sqrt(bcX * bcX + bcY * bcY + bcZ * bcZ);

        // Защита от деления на ноль
        if (magnitudeBA == 0 || magnitudeBC == 0) {
            return 0f;
        }

        // cos(angle) = dotProduct / (|BA| * |BC|)
        float cosAngle = dotProduct / (magnitudeBA * magnitudeBC);

        // Ограничиваем значение cos от -1 до 1 (защита от ошибок округления)
        cosAngle = Math.max(-1.0f, Math.min(1.0f, cosAngle));

        // Вычисляем угол в радианах и конвертируем в градусы
        float angleRadians = (float) Math.acos(cosAngle);

        return (float) Math.toDegrees(angleRadians);
    }

    private KeyPointPosition findKeyPointByName(List<KeyPointPosition> keyPoints, String name) {
        return keyPoints.stream()
                .filter(kp -> kp.getKeyPointName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    @Override
    public BestPoseData comparePoses(List<PoseData> reference, PoseData detected) {
        log.info("Comparing poses");
        float bestRes = 0.0f;
        PoseData bestReference = reference.get(0);
        for (PoseData ref : reference) {
            if (ref.getKeyPoints().size() != detected.getKeyPoints().size()) {
                return new BestPoseData(null, 0.0f);
            }

            float totalSimilarity = 0.0f;
            int pointCount = ref.getKeyPoints().size();

            for (int i = 0; i < pointCount; i++) {
                KeyPointPosition refPoint = ref.getKeyPoints().get(i);
                KeyPointPosition detPoint = detected.getKeyPoints().get(i);

                float distance = calculateDistance(refPoint, detPoint);
                float similarity = 1.0f / (1.0f + distance);
                totalSimilarity += similarity;
            }
            float res = totalSimilarity / pointCount;
            if (res > bestRes) {
                bestRes = res;
                bestReference = ref;
            }
        }

        return new BestPoseData(bestReference, bestRes);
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
                        .affectedPoint1(refPoint.getKeyPointName())
                        .affectedPoint2(detPoint.getKeyPointName())
                        .deviationValue(distance)
                        .errorRule(ErrorRule.builder()
                                .ruleId(UUID.randomUUID())
                                .deviationType(DeviationType.POSITION)
                                .threshold(threshold)
                                .exerciseType("base")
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
                                .exerciseType("base")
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
