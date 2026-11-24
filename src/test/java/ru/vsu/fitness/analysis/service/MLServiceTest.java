package ru.vsu.fitness.analysis.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import ru.vsu.fitness.analysis.cache.PoseCache;
import ru.vsu.fitness.analysis.client.MLServiceClient;
import ru.vsu.fitness.analysis.entity.AngleMeasurement;
import ru.vsu.fitness.analysis.entity.Deviation;
import ru.vsu.fitness.analysis.entity.KeyPointPosition;
import ru.vsu.fitness.analysis.entity.PoseData;
import ru.vsu.fitness.analysis.entity.enums.PoseType;
import ru.vsu.fitness.analysis.service.factory.PoseDataFactory;
import ru.vsu.fitness.analysis.service.impl.MLBasedPoseAnalysisService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class MLServiceTest {
    private final MLServiceClient client = Mockito.mock(MLServiceClient.class);
    private final PoseDataFactory poseDataFactory = Mockito.mock(PoseDataFactory.class);
    private final PoseCache poseCache = Mockito.mock(PoseCache.class);
    private final MLBasedPoseAnalysisService mlBasedPoseAnalysisService = new MLBasedPoseAnalysisService(client, poseDataFactory, poseCache);

    @Test
    public void comparePosesTest() {
        KeyPointPosition positionRef = KeyPointPosition.builder().x(0.0f).y(0.0f).z(0.0f).build();
        AngleMeasurement angleRef = AngleMeasurement.builder().value(25.0f).build();
        PoseData ref = new PoseData(
                UUID.randomUUID(),
                Collections.singletonList(positionRef),
                Collections.singletonList(angleRef),
                0.95f, PoseType.REFERENCE
        );
        KeyPointPosition positionDet = KeyPointPosition.builder().x(0.1f).y(-0.1f).z(0.01f).build();
        AngleMeasurement angleDet = AngleMeasurement.builder().value(25.91f).build();
        PoseData det = new PoseData(
                UUID.randomUUID(),
                Collections.singletonList(positionDet),
                Collections.singletonList(angleDet),
                0.8f, PoseType.DETECTED
        );
        List<PoseData> list = new ArrayList<>();
        list.add(ref);

        float expected = 0.87582976f;
        float actual = mlBasedPoseAnalysisService.comparePoses(list, det).score();

        Assertions.assertEquals(expected, actual);
    }

    @Test
    public void deviationsTest() {
        KeyPointPosition positionRef = KeyPointPosition.builder().x(0.0f).y(0.0f).z(0.0f).build();
        AngleMeasurement angleRef = AngleMeasurement.builder().value(25.0f).build();
        PoseData ref = new PoseData(UUID.randomUUID(),
                Collections.singletonList(positionRef),
                Collections.singletonList(angleRef),
                0.95f, PoseType.REFERENCE);
        KeyPointPosition positionDet = KeyPointPosition.builder().x(0.0f).y(0.0f).z(0.0f).build();
        AngleMeasurement angleDet = AngleMeasurement.builder().value(25.0f).build();
        PoseData det = new PoseData(
                UUID.randomUUID(),
                Collections.singletonList(positionDet),
                Collections.singletonList(angleDet),
                0.8f, PoseType.DETECTED
        );

        List<Deviation> exp = new ArrayList<>();
        List<Deviation> act = mlBasedPoseAnalysisService.detectDeviations(ref, det);

        Assertions.assertEquals(exp, act);
    }
}
