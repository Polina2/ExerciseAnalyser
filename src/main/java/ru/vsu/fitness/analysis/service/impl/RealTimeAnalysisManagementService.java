package ru.vsu.fitness.analysis.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.vsu.fitness.analysis.entity.*;
import ru.vsu.fitness.analysis.entity.enums.PoseType;
import ru.vsu.fitness.analysis.entity.enums.SeverityLevel;
import ru.vsu.fitness.analysis.repository.AnalysisSessionRepository;
import ru.vsu.fitness.analysis.service.AnalysisManagementService;
import ru.vsu.fitness.analysis.service.ErrorDetectionService;
import ru.vsu.fitness.analysis.service.FeedbackGenerationService;
import ru.vsu.fitness.analysis.service.PoseAnalysisService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RealTimeAnalysisManagementService implements AnalysisManagementService {
    private final PoseAnalysisService poseAnalysisService;
    private final ErrorDetectionService errorDetectionService;
    private final FeedbackGenerationService feedbackService;
    private final AnalysisSessionRepository sessionRepository;

    @Transactional
    public AnalysisSession startAnalysisSession(String userId, UUID exerciseId, String videoStreamId) {
        log.info("Starting analysis session for user: {}, exercise: {}", userId, exerciseId);

        AnalysisSession session = AnalysisSession.builder()
                .sessionId(UUID.randomUUID())
                .userId(userId)
                .exerciseId(exerciseId)
                .videoStreamId(videoStreamId)
                .build();

        session.startAnalysis();
        sessionRepository.save(session);

        return session;
    }

    @Transactional
    public AnalysisFrame processFrame(AnalysisSession session, byte[] frameData) {
        log.info("Processing frame for session: {}", session.getSessionId());

        if (!session.isActive()) {
            throw new IllegalStateException("Session is not active");
        }

        // Извлечение позы из кадра
        PoseData detectedPose = poseAnalysisService.extractPoseFromFrame(frameData);

        // Получение эталонной позы (в реальном приложении из ExerciseService)
        PoseData referencePose = getReferencePose(session.getExerciseId());

        // Сравнение поз
        Float similarity = poseAnalysisService.comparePoses(referencePose, detectedPose);

        // Обнаружение отклонений
        List<Deviation> deviations = poseAnalysisService.detectDeviations(referencePose, detectedPose);

        // Оценка серьезности отклонений
        deviations.forEach(deviation -> {
            deviation.getErrorRule().setSeverityLevel(errorDetectionService.evaluateSeverity(deviation, "intermediate"));
        });

        // Создание кадра анализа
        AnalysisFrame frame = new AnalysisFrame(session.getFrames().size() + 1);
        frame.setDetectedPose(detectedPose);
        frame.setReferencePose(referencePose);
        frame.setDeviations(deviations);
        frame.setSimilarityScore(similarity);

        session.getFrames().add(frame);

        // Генерация обратной связи в реальном времени
        deviations.stream()
                .filter(errorDetectionService::requiresImmediateFeedback)
                .forEach(deviation -> {
                    String feedback = feedbackService.generateRealTimeFeedback(deviation, "intermediate");
                    streamRealTimeFeedback(session, feedback);
                });

        return frame;
    }

    @Transactional
    public AnalysisResult completeAnalysis(AnalysisSession session) {
        log.info("Completing analysis for session: {}", session.getSessionId());

        session.completeAnalysis();
        sessionRepository.save(session);

        // Подсчет результатов
        List<Deviation> allDeviations = session.getFrames().stream()
                .flatMap(frame -> frame.getDeviations().stream())
                .toList();

        List<Deviation> criticalErrors = allDeviations.stream()
                .filter(d -> d.getErrorRule().getSeverityLevel() == SeverityLevel.CRITICAL || d.getErrorRule().getSeverityLevel() == SeverityLevel.HIGH)
                .toList();

        List<Deviation> minorErrors = allDeviations.stream()
                .filter(d -> d.getErrorRule().getSeverityLevel() == SeverityLevel.LOW || d.getErrorRule().getSeverityLevel() == SeverityLevel.MEDIUM)
                .toList();

        // Вычисление общей оценки
        float averageSimilarity = session.getFrames().stream()
                .map(AnalysisFrame::getSimilarityScore)
                .reduce(0.0f, Float::sum) / session.getFrames().size();

        float overallScore = averageSimilarity * 100;

        // Идентификация паттернов компенсации
        List<CompensationPattern> patterns = criticalErrors.stream()
                .map(poseAnalysisService::identifyCompensationPattern)
                .collect(Collectors.toList());

        // Генерация итогового отчета
        String summaryFeedback = generateSummaryFeedback(overallScore, criticalErrors.size());

        AnalysisResult result = AnalysisResult.builder()
                .resultId(UUID.randomUUID())
                .sessionId(session.getSessionId())
                .overallScore(overallScore)
                .errors(allDeviations)
                .compensationPatterns(patterns)
                .summaryFeedback(summaryFeedback)
                .generatedAt(LocalDateTime.now())
                .build();

        return result;
    }

    public void streamRealTimeFeedback(AnalysisSession session, String feedback) {
        log.info("Streaming feedback for session {}: {}", session.getSessionId(), feedback);
        // В реальном приложении здесь будет отправка через WebSocket
    }

    public List<AnalysisSession> getActiveSessions(String userId) {
        return sessionRepository.findActiveSessionsByUser(userId);
    }

    public AnalysisResult getResult(UUID sessionId) {
        // В реальном приложении результат сохраняется в БД
        // Здесь упрощенная реализация
        return null;
    }

    public List<CompensationPattern> getPatterns(String deviationType) {
        // В реальном приложении запрос к базе данных
        return new ArrayList<>();
    }

    private PoseData getReferencePose(UUID exerciseId) {
        // В реальном приложении запрос к ExerciseService
        // Здесь заглушка для демонстрации
        return PoseData.builder()
                .poseId(UUID.randomUUID())
                .keyPoints(List.of(
                        new KeyPointPosition("left_shoulder", 0.3f, 0.4f, 0.0f, 0.95f),
                        new KeyPointPosition("right_shoulder", 0.7f, 0.4f, 0.0f, 0.95f),
                        new KeyPointPosition("left_elbow", 0.2f, 0.6f, 0.0f, 0.90f),
                        new KeyPointPosition("right_elbow", 0.8f, 0.6f, 0.0f, 0.90f)
                ))
                .angles(List.of(
                        new AngleMeasurement(UUID.randomUUID(), "left_elbow_angle", 90.0f, KeyPointPosition.builder().keyPointName("left_elbow").build()),
                        new AngleMeasurement(UUID.randomUUID(), "right_elbow_angle", 90.0f, KeyPointPosition.builder().keyPointName("right_elbow").build())
                ))
                .confidenceScore(0.95f)
                .type(PoseType.REFERENCE)
                .build();
    }

    private String generateSummaryFeedback(float score, int criticalErrors) {
        if (score >= 90) {
            return "Отличное выполнение! Техника на высоте.";
        } else if (score >= 70) {
            return "Хорошее выполнение, но есть небольшие недочеты.";
        } else if (score >= 50) {
            return "Удовлетворительное выполнение. Рекомендуется работа над техникой.";
        } else {
            return "Требуется значительная работа над техникой выполнения упражнения.";
        }
    }
}
