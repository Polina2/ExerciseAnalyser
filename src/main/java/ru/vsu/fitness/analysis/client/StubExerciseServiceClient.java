package ru.vsu.fitness.analysis.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.vsu.fitness.analysis.entity.AngleMeasurement;
import ru.vsu.fitness.analysis.entity.KeyPointPosition;
import ru.vsu.fitness.analysis.entity.PoseData;
import ru.vsu.fitness.analysis.entity.enums.PoseType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
public class StubExerciseServiceClient implements ExerciseServiceClient {
    @Override
    public List<PoseData> getReferencePose(UUID exerciseId) {
        log.info("Getting reference pose for exercise: {}", exerciseId);
        List<PoseData> poseDataList = new ArrayList<>();

        PoseData poseData3 = PoseData.builder()
                .poseId(UUID.randomUUID())
                .confidenceScore(0.95f)
                .type(PoseType.REFERENCE)
                .build();

        List<KeyPointPosition> keyPoints3 = List.of(
                new KeyPointPosition("left_shoulder", 0.3f, 0.4f, 0.0f, 0.95f),
                new KeyPointPosition("right_shoulder", 0.7f, 0.4f, 0.0f, 0.95f),
                new KeyPointPosition("left_elbow", 0.2f, 0.6f, 0.0f, 0.90f),
                new KeyPointPosition("right_elbow", 0.8f, 0.6f, 0.0f, 0.90f)
        );

        keyPoints3.forEach(kp -> kp.setPoseData(poseData3));
        poseData3.setKeyPoints(keyPoints3);

        // Создаем углы

        List<AngleMeasurement> angles3 = List.of(
                new AngleMeasurement(UUID.randomUUID(), "left_elbow_angle", 90.0f, "leftElbow"),
                new AngleMeasurement(UUID.randomUUID(), "right_elbow_angle", 90.0f, "rightElbow")
        );

        angles3.forEach(angle -> angle.setPoseData(poseData3));
        poseData3.setAngles(angles3);
        poseDataList.add(poseData3);


        //1
        PoseData poseData1 = PoseData.builder()
                .poseId(UUID.randomUUID())
                .confidenceScore(0.94f)
                .type(PoseType.REFERENCE)
                .build();

        List<KeyPointPosition> keyPoints1 = List.of(
                new KeyPointPosition("left_shoulder", 0.8f, 0.1f, 0.0f, 0.9f),
                new KeyPointPosition("right_shoulder", 0.7f, 0.4f, 0.0f, 0.75f),
                new KeyPointPosition("left_elbow", 0.4f, 0.5f, 0.2f, 0.60f),
                new KeyPointPosition("right_elbow", 0.2f, 0.6f, 0.0f, 0.70f)
        );

        keyPoints1.forEach(kp -> kp.setPoseData(poseData1));
        poseData1.setKeyPoints(keyPoints1);

        // Создаем углы

        List<AngleMeasurement> angles1 = List.of(
                new AngleMeasurement(UUID.randomUUID(), "left_elbow_angle", 45.0f, "leftElbow"),
                new AngleMeasurement(UUID.randomUUID(), "right_elbow_angle", 115.0f, "rightElbow")
        );

        angles1.forEach(angle -> angle.setPoseData(poseData1));
        poseData1.setAngles(angles1);
        poseDataList.add(poseData1);


//2
        PoseData poseData2 = PoseData.builder()
                .poseId(UUID.randomUUID())
                .confidenceScore(0.97f)
                .type(PoseType.REFERENCE)
                .build();

        List<KeyPointPosition> keyPoints2 = List.of(
                new KeyPointPosition("left_shoulder", 0.35f, 0.45f, 0.1f, 0.95f),
                new KeyPointPosition("right_shoulder", 0.7f, 0.42f, 0.0f, 0.95f),
                new KeyPointPosition("left_elbow", 0.3f, 0.61f, 2.0f, 0.90f),
                new KeyPointPosition("right_elbow", 0.9f, 0.6f, 0.1f, 0.80f)
        );

        keyPoints2.forEach(kp -> kp.setPoseData(poseData2));
        poseData2.setKeyPoints(keyPoints2);

        // Создаем углы

        List<AngleMeasurement> angles2 = List.of(
                new AngleMeasurement(UUID.randomUUID(), "left_elbow_angle", 110.0f, "leftElbow"),
                new AngleMeasurement(UUID.randomUUID(), "right_elbow_angle", 70.0f, "rightElbow")
        );

        angles2.forEach(angle -> angle.setPoseData(poseData2));
        poseData2.setAngles(angles2);
        poseDataList.add(poseData2);

        return poseDataList;
    }
}
