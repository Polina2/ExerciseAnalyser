package ru.vsu.fitness.analysis.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.vsu.fitness.analysis.dto.KeyPoint;
import ru.vsu.fitness.analysis.dto.PoseDetectionRequest;
import ru.vsu.fitness.analysis.dto.PoseDetectionResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Slf4j
@Component
public class StubMLServiceClient implements MLServiceClient{
    private final Random random = new Random();

    @Override
    public PoseDetectionResponse detectPose(PoseDetectionRequest request) {
        log.info("Stub ML Service: detecting pose from frame (size: {} bytes)",
                request.getFrameData() != null ? request.getFrameData().length : 0);

        // Имитация задержки обработки (100-300ms)
        try {
            Thread.sleep(100 + random.nextInt(200));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Генерируем тестовые ключевые точки позы
        List<KeyPoint> keyPoints = generateTestKeyPoints();

        // Генерируем confidence score (0.85 - 0.99)
        float confidence = 0.85f + (random.nextFloat() * 0.14f);

        PoseDetectionResponse response = new PoseDetectionResponse(keyPoints, confidence);

        log.debug("Stub ML Service: detected {} key points with confidence {}",
                keyPoints.size(), confidence);

        return response;
    }

    private List<KeyPoint> generateTestKeyPoints() {
        List<KeyPoint> keyPoints = new ArrayList<>();

        // Базовые координаты для эталонной позы (нормализованные 0-1)
        keyPoints.add(createKeyPoint("nose", 0.5f, 0.2f, 0.0f));
        keyPoints.add(createKeyPoint("left_eye", 0.48f, 0.18f, 0.0f));
        keyPoints.add(createKeyPoint("right_eye", 0.52f, 0.18f, 0.0f));
        keyPoints.add(createKeyPoint("left_ear", 0.45f, 0.2f, 0.0f));
        keyPoints.add(createKeyPoint("right_ear", 0.55f, 0.2f, 0.0f));

        keyPoints.add(createKeyPoint("left_shoulder", 0.35f, 0.35f, 0.0f));
        keyPoints.add(createKeyPoint("right_shoulder", 0.65f, 0.35f, 0.0f));
        keyPoints.add(createKeyPoint("left_elbow", 0.25f, 0.5f, 0.0f));
        keyPoints.add(createKeyPoint("right_elbow", 0.75f, 0.5f, 0.0f));
        keyPoints.add(createKeyPoint("left_wrist", 0.2f, 0.65f, 0.0f));
        keyPoints.add(createKeyPoint("right_wrist", 0.8f, 0.65f, 0.0f));

        keyPoints.add(createKeyPoint("left_hip", 0.4f, 0.6f, 0.0f));
        keyPoints.add(createKeyPoint("right_hip", 0.6f, 0.6f, 0.0f));
        keyPoints.add(createKeyPoint("left_knee", 0.38f, 0.75f, 0.0f));
        keyPoints.add(createKeyPoint("right_knee", 0.62f, 0.75f, 0.0f));
        keyPoints.add(createKeyPoint("left_ankle", 0.37f, 0.9f, 0.0f));
        keyPoints.add(createKeyPoint("right_ankle", 0.63f, 0.9f, 0.0f));

        return keyPoints;
    }

    private KeyPoint createKeyPoint(String name, float x, float y, float z) {
        // Добавляем небольшую случайность для имитации реальных данных
        float noise = 0.02f;
        float xNoise = x + (random.nextFloat() - 0.5f) * noise;
        float yNoise = y + (random.nextFloat() - 0.5f) * noise;

        // Confidence для каждой точки (0.8 - 1.0)
        float confidence = 0.8f + (random.nextFloat() * 0.2f);

        return new KeyPoint(name, xNoise, yNoise, z, confidence);
    }
}
